package com.hcn.autocan.raise.GS;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.annotation.SuppressLint;
import android.carsource.McuConstant;
import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.format.DateFormat;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2019/11/18
 * Description:
 * 19款GS8, 19款GM6,19款GA6
 * 20款GS4，20款GM8
 * 2020/10/14 +20款GS5，17款GS3高配，21款GS3
 * 2020/10/22 +20款GS8
 */
public class RaiseTrumpchiDecoder extends CanDataBaseDecorder {

    int[][] menuGS8 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
    };

    int[][] menuGS8_20 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_panorama, R.string.raz_chAn_cam},
            { R.drawable.can_car_pc, R.string.muti_media_buttons },
    };

    int[][] menuGM6 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    int[][] menuGS4 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            { R.drawable.can_car_pc, R.string.muti_media_buttons },
    };

    int[][] menuGM6_btn = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            { R.drawable.can_car_pc, R.string.muti_media_buttons },
    };

    int[][] QZ_EV_MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_power, R.string.new_energy}
    };

    int[][] QZ_EV_MenuItemData_btn = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_power, R.string.new_energy},
            { R.drawable.can_car_pc, R.string.muti_media_buttons },
    };

    GS_CanbusData mCanbusData;

    private byte[] airArr = null;
    private byte[] airArr2 = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView;
    protected CanAirWindowDisp mAirView_rear;

    private LinearLayout layout_360_ctrl_GS4 = null;

    int[] VISIBLE_ID_GS4 = {
            R.id.air_set_air_off_on,
            R.id.air_set_dual,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_rear,
            R.id.air_set_ion,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_mode_rear
    };

    int[] INVISIBLE_ID_GS4 = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,

    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_info,
            R.id.air_set_filter,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    //不隐藏ACMax
    int[] AIR_INVISIBLE_ID_GA6 = {
            R.id.air_set_info,
            R.id.air_set_filter,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    //带后座空调，带Rear，3ZONE
    int[] AIR_VISIBLE_ID_GS8_GM8 = {
            R.id.air_set_wind_mode,
            R.id.air_set_ion,
            R.id.air_set_zone,
            R.id.air_set_rear_switch,
            R.id.air_set_rear,
            R.id.air_set_wind_mode_rear
    };

    //带Rear
    int[] AIR_VISIBLE_ID_GM6 = {
            R.id.air_set_wind_mode,
            R.id.air_set_ion,
            R.id.air_set_rear_switch,
            R.id.air_set_wind_mode_rear
    };

    //带后空调反控界面
    int[] AIR_VISIBLE_ID = {
            R.id.air_set_wind_mode,
            R.id.air_set_ion,
            R.id.air_set_wind_mode_rear
    };

    int[] INVISIBLE_ID_REAR = {
//            R.id.air_set_fan_dec_rear,
//            R.id.air_set_fan_add_rear,
//            R.id.air_set_air_off_on_rear,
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
//            R.id.air_set_auto_rear,
            R.id.air_set_dual_rear
    };

    public RaiseTrumpchiDecoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GM8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8
        ) {
            air_obj.setVisibleID(AIR_VISIBLE_ID_GS8_GM8);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GM6) {
            air_obj.setVisibleID(AIR_VISIBLE_ID_GM6);
        } else {
            air_obj.setVisibleID(AIR_VISIBLE_ID);
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4){
            air_obj.setVisibleID(VISIBLE_ID_GS4);
            air_obj.setInvisibleID(INVISIBLE_ID_GS4);
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GA6) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_GA6);
        } else {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        }
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4) {
            //全景2与触摸坐标
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;
                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            Button btn_temp;
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_up);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button2);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_down);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button3);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_left);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button4);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_right);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button5);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.ok_en);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button6);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_ford_vertical_parking);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button7);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_ford_parallel_parking);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button8);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string._2d_return);

                            myHandler.removeMessages(DISMISS_ICON);
                            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            break;
                        case MotionEvent.ACTION_MOVE:
                            break;
                        case MotionEvent.ACTION_UP:
                            //发送坐标，原车分辨率1280x720
                            int mX = (int) (event.getX() / 1024.0 * 1280.0);
                            int mY = (int) (event.getY() / 600.0 * 720.0);
                            byte[] data = new byte[6];
                            data[0] = (byte) 0xC9;
                            data[1] = 0x04;
                            data[2] = 0x02;
                            data[3] = (byte) (mY >> 4);
                            data[4] = (byte) ((mY & 0x0F) << 4 + mX >> 8);
                            data[5] = (byte) (mX & 0xFF);
                            sendCmdToCan(data, data.length);
                            break;
                    }
                }
            });
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4){
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl_GS4 = (LinearLayout) mRadarVedioView.getLayout().findViewById(
                                    R.id.layout_360_ctrl);
                            layout_360_ctrl_GS4.setVisibility(View.VISIBLE);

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
                            btn_temp.setText(R.string.str_foreground_panorama);
                            btn_temp.setTextSize(20.0f);

                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.hw_cq_cam_front_right);
                            btn_temp.setTextSize(20.0f);

                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_back_panoramic);
                            btn_temp.setTextSize(20.0f);

                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.hw_cq_cam_horizontal_all);
                            btn_temp.setTextSize(20.0f);

                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.hw_cq_cam_vertical_all);
                            btn_temp.setTextSize(20.0f);

                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn_temp.setVisibility(View.GONE);

                            myHandler.removeMessages(DISMISS_ICON);
                            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            break;
                        case MotionEvent.ACTION_MOVE:
                            break;
                        case MotionEvent.ACTION_UP:
                            break;
                    }
                }
            });
        } else if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_19QZ_EV ) {//19祺智EV不带视频切换，屏蔽掉
            //视频切换
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.SetRadarDisplay(1, true);
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl =  mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;

                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);

                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);

                            myHandler.removeMessages(DISMISS_ICON);
                            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            break;
                        case MotionEvent.ACTION_MOVE:
                            break;
                        case MotionEvent.ACTION_UP:
                            break;
                    }
                }
            });
        }

        if (mCanbusData == null) {
            mCanbusData = new GS_CanbusData();
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GM8) {
            initSetting20GM8();
        } else {
            initSetting();
        }
        msgHandler.sendEmptyMessage(SEND_CAR_TYPE);

        initVirtualButton();
    }

    private VirtualButtonData mVBData;

    @Override
    public VirtualButtonData getVirtualButtonData() {
        return mVBData;
    }

    private void initVirtualButton(){
        mVBData = new VirtualButtonData();
        mVBData.buttonText = new ArrayList<>();
        mVBData.buttonText.add(getStr(R.string.GolfLeftseatheating) + " " + getStr(R.string.hw_gm_close));
        mVBData.buttonText.add(getStr(R.string.GolfRightseatheating) + " " + getStr(R.string.hw_gm_close));
        mVBData.hasButton = new ArrayList<>();
        for(int i=0; i<mVBData.buttonText.size(); i++){
            mVBData.hasButton.add(true);
        }
    }

    @Override
    public void onTouchVirtualButton(View v, MotionEvent event) {
        super.onTouchVirtualButton(v, event);
        byte[] data = new byte[4];
        data[0] = (byte) 0x83;
        data[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.button1:
                data[2] = (byte) 0x16;
                break;
            case R.id.button2:
                data[2] = (byte) 0x17;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            data[3] = (byte) 0x02;
            sendCmdToCan(data, data.length);
        }else if (event.getAction() == MotionEvent.ACTION_UP) {
            data[3] = (byte) 0x01;
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8 == CanApp.getCanBusType()) {
            return menuGS8;
        }else if(AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8 == CanApp.getCanBusType()){
            return menuGS8_20;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GM6
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GA6
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GM8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_AXELA_BUTTON
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GA4_18
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GE3_18) {
            return menuGM6;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_17_GS3_HI
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_GS3){
            return menuGM6_btn;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19QZ_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18_MIX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_TRUMPCHI_20AIONS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_22_AIRTREK_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES) {
            return QZ_EV_MenuItemData;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4 ){
            return QZ_EV_MenuItemData_btn;
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GS4){
            return menuGS4;
        } else {
            return null;
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_panorama) {
            handle360Video(true);
        }else if (imageID == R.drawable.can_power) {
            canActivity.switchFragment(NewEnergyFragment.class.getName());
        }else if (imageID == R.drawable.can_car_pc){
            canActivity.switchFragment(VirtualButtonFragment.class.getName());
        }
    }

    @Override
    public void RequestData() {
        // 请求数据
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x10, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x24, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x30, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x52, 0);
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new GS_CanbusData();
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0] & 0xFF) {
            case 0x10:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readVACInfo(pData);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x11:
                if (!Util.checkDiff(pData, airArr2, pData[1], 2)) {
                    return false;
                }
                readVACRearInfo(pData);
                airArr2 = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x12:
                if (pData[1] == 2) {//有按键状态
                    if (pData[3] == 0x01) {//按下
                        handleSWCPress(pData[2] & 0xFF);
                    } else if (pData[3] == 0x00) {// 释放
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                } else if (pData[1] == 1) {//无按键状态
                    handleSWCPress(pData[2] & 0xFF);
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x14:
                break;
            case 0x24:
                ReadCarDoorInfo(pData, size);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x31:      //方向盘转角信息所有车型, GS8带全景，GM6不带
                if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8 == CanApp.getCanBusType()) {
                    return false;
                }
                readAngleInfo(pData, size);
                break;
            case 0x32:
                readRearRadarInfo(pData, size);
                break;
            case 0x33:
                readFrontRadarInfo(pData, size);
                break;
            case 0x40:
                break;
            case 0x41:
                //全景信息2，仅主机发送指令
                break;
            case 0x50:
                //ReadKnobInfo(pData, size);
                readPanelInfo(pData);
                break;
            case 0x52:      //车辆设置所有车型, 座椅左右加热与中控设置
            case 0x55:
            case 0x58:
                if (pData[2] == 0x16 || pData[2] == 0x17) {
                    if (Util.isPort()) {
                        mAirView.Refresh();    //空调弹框
                    } else {
                        if (CanApp.air_show && air_obj.getWind_level() > 0) {    //空调ICON
                            mAirView.Refresh();    //空调弹框
                        } else {
                            if (mAirView.getShow()) {
                                mAirView.HideMsg();
                            }
                        }
                    }
                }
                ReadSetting(pData, size);
                break;
            case 0x53:
                readNewEnergy(pData, size);
                break;
            case 0x7D:
                if ((pData[2]&0xff)==0x80){
                    if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GS4||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GS4_18||
                            CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GS4|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GS4_18_MIX||
                            CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_20_GS4_MIX|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_22_GS4){
                        if ((pData[4]&0xff)==0x01){
                            readPanelKeyInfo(pData[3]&0xff);
                        }else if ((pData[4]&0xff)==0x00){
                            handleSWCRelease(mCurrentSWCKeyCode);
                        }else if ((pData[4]&0xff)==0x02){
                            handleSWCLongPress();
                        }
                    }
                }
                break;
        }
        return false;
    }

    boolean value_360=false;
    private void readPanelKeyInfo(int keycode){
        if (mCurrentSWCKeyCode == keycode) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x02:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x03:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x04:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x05:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x06://开关屏
                break;
            case 0x07:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_UP;
                break;
            case 0x08:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_DOWN;
                break;
            case 0x09:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_VOL_ADD;
                break;
            case 0x0A:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_VOL_DEC;
                break;
            case 0x0B:
                mCurrentSWCKeyCode= McuConstant.K_ENTER;
                break;
            case 0x0C:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x0D:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0E:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x0F:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x10:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x11:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x12:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x13:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x14:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x15:
                Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
                break;
            case 0x16:
                break;
            case 0x17:
                Util.goToFragment(mServiceContext,HW_SettingFragmet.class.getName());
                break;
            case 0x18:
                if (value_360){
                  value_360=false;
                }else {
                    value_360=true;
                }
                handle360Video(value_360);
                break;
            case 0x19:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0xFF:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MENU;
                break;
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode == keycode) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x11:
                if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                }
                break;
            case 0x12://seek+
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13://seek-
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:// 音量长按500MS
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x30:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x31:
                if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES){
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x33:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
                break;
            default:
                mCurrentSWCKeyCode = 0;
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

    @Override
    public void handleSWCLongPress() {
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
        switch (mCurrentSWCKeyCode){
            case OpandoraKeyIndex.KEY_MODE:
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
                break;
        }
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] playData = new byte[12];
        playData[0] = (byte) 0xC0;
        playData[1] = 0x0A;
        playData[2] = 0x08;
//        playData[3] = 0x08;
        playData[3] = 0x00;
        playData[4] = (byte) (mTotleIndex >> 8);
        playData[5] = (byte) mTotleIndex;
        playData[6] = (byte) (mCurrentIndex >> 8);
        playData[7] = (byte) mCurrentIndex;
        int mCurrTime = mHour * 60 * 60 + mMinute * 60 + mSecond;
        playData[8] = 0;
        playData[9] = 0;
        playData[10] = (byte) (mCurrTime >> 8);
        playData[11] = (byte) mCurrTime;
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(playData, playData.length);
        }
        //协议是小头方式存储LE，实际是大头方式存储BE
        String className = "UTF-16BE";
        byte[] textData = new byte[37];
        textData[0] = (byte) 0xC0;
        textData[1] = (byte) 35;
        textData[2] = (byte) 0x08;
//        textData[3] = (byte) 0x08;
        textData[3] = (byte) 0xFF;
        textData[4] = (byte) 0x10;
        textData[5] = (byte) 0x01;
        textData[6] = (byte) 30;

        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes(className).length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
                    if (TitleArray.length > 30) {
                        System.arraycopy(TitleArray, 0, textData, 7, 30);
                    } else {
                        System.arraycopy(TitleArray, 0, textData, 7, TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            for (int j = 7; j < textData.length; j++) {
                textData[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(textData, textData.length);
        }
    }

    //协议可能有错，减少一次媒体源类型,验证模拟器
    @Override
    public boolean RadioInfo() {
        byte[] pData = new byte[7];
        pData[0] = (byte) 0xC0;
        pData[1] = 0x05;
//        pData[2] = 0x01;
        pData[2] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {
            pData[3] = (byte) ((byte) RadioInfoData.RadioInfo_band + 1);
        } else {
            pData[3] = (byte) (RadioInfoData.RadioInfo_band - 3 + 0x10);
        }
        pData[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
            pData[6] = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
        } else {
            if (RadioInfoData.RadioInfo_FreqNum > 0) {
                pData[6] = (byte) 6;
            } else {
                pData[6] = (byte) 0;
            }
        }
        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        byte[] data = new byte[21];
        data[0] = (byte) 0xC0;
        data[1] = 19;
        data[2] = 0x05;
        switch (BTinfo2.bt_status) {
            case BTinfo2.CALL_STATE_INCALL:
                data[3] = 0x02;
                if (mInCallThread == null) {
                    mInCallThread = new InCallTimeThread();
                    isInCall = true;
                    mInCallThread.start();
                }
                break;
            case BTinfo2.CALL_STATE_RINGING:
                data[3] = 0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
                data[3] = 0x03;
                break;
            case BTinfo2.CALL_STATE_FREE:
            default:
                data[3] = 0x00;
                isInCall = false;
                break;
        }
        data[4] = (byte) (inCallTime >> 8);
        data[5] = (byte) inCallTime;
        data[6] = 0x01;
        data[7] = 13;
        String bt_phone_name = BTinfo.mBTCALLNumber;
        if (BTinfo.mBTCALLNumber == null) {
            bt_phone_name = "   ";
        }
        if (bt_phone_name != null) {
            if (bt_phone_name.length() > 13) {
                bt_phone_name = bt_phone_name.substring(0, 13);
            }
        }
        try {
            byte[] temp = bt_phone_name.getBytes("ISO-8859-1");
            for (int i = 0; i < temp.length; i++) {
                data[8 + i] = temp[i];
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        sendCmdToCan(data, data.length);
    }

    private int inCallTime = 0;
    private Thread mInCallThread = null;
    private boolean isInCall = false;

    private class InCallTimeThread extends Thread {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while (isInCall) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                inCallTime++;
                BtInfo(0);
            }
            inCallTime = 0;
            mInCallThread = null;
            BtInfo(0);
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Time time = new Time();
        time.setToNow();
        if (time.second % 3 == 0) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8) {
                //协议没有19款GS8车型数据
//                SendData( canBusSetCartype , 0x02 , 0x00 );
            }

            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GA4_18) {
                SendData(canBusSetCartype, 0x02, 0x01);
            }
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18_MIX){
                SendData(canBusSetCartype, 0x02, 0x02);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GE3_18) {
                SendData(canBusSetCartype, 0x02, 0x03);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18) {
                SendData(canBusSetCartype, 0x02, 0x04);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19QZ_EV) {
                SendData(canBusSetCartype, 0x02, 0x05);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GM6) {
                SendData(canBusSetCartype, 0x02, 0x06);
            }
            if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_GA6 == CanApp.getCanBusType()) {
                SendData(canBusSetCartype, 0x02, 0x07);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GS4) {
                SendData(canBusSetCartype, 0x02, 0x08);
            }
            if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GM8 == CanApp.getCanBusType()) {
                SendData(canBusSetCartype, 0x02, 0x09);
            }
            if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS5 == CanApp.getCanBusType()) {
                SendData(canBusSetCartype, 0x02, 0x0A);
            }
            if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_17_GS3_HI == CanApp.getCanBusType()) {
                SendData(canBusSetCartype, 0x02, 0x0B);
            }
            if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_GS3 == CanApp.getCanBusType()) {
                SendData(canBusSetCartype, 0x02, 0x0C);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8) {
                SendData(canBusSetCartype, 0x02, 0x0D);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
                SendData(canBusSetCartype, 0x02, 0x0E);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4) {
                SendData(canBusSetCartype, 0x02, 0x0F);
            }
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8){
                SendData(canBusSetCartype, 0x02, 0x10);
            }
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_TRUMPCHI_20AIONS){
                SendData(canBusSetCartype, 0x02, 0x0A);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_22_AIRTREK_EV){
                SendData(canBusSetCartype, 0x02, 0x81);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES){
                SendData(canBusSetCartype, 0x02, 0x41);
            }
        }
        sendTimeInfo();
    }
    private void sendTimeInfo() {
        Calendar mCalendar = Calendar.getInstance();
        byte[] data = new byte[6];
        data[0] = (byte) 0xC8;
        data[1] = 0x04;
        data[2] = (byte) mCalendar.get(Calendar.MINUTE);
        if(DateFormat.is24HourFormat(mServiceContext)) {
            data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            data[4] = 0x01;//
            data[5] = (byte) 0x01;
        }else{
            data[3] = (byte) mCalendar.get(Calendar.HOUR);
            data[4] = 0x00;//
            if(mCalendar.get(Calendar.AM_PM) == Calendar.PM){
                data[5] = (byte) 0x01;
            }else{
                data[5] = 0x00;
            }
        }
        if(mCalendar.get(Calendar.SECOND) % 59 == 0) {
            sendCmdToCan(data, data.length);
        }
    }

    //空调信息与反控
    private void readVACInfo(byte[] pData) {
        if (Util.getData(pData[3], 7) == 0) {
            air_obj.cycleMode(1);//内循环1
        } else if (Util.getData(pData[3], 7) == 1) {
            air_obj.cycleMode(2);//外循环2
        }

        air_obj.frontDisFog(Util.getData(pData[3], 6));
        air_obj.rearDisFog(Util.getData(pData[3], 5));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 4), Util.getData(pData[3], 3)));
        air_obj.autoMode(Util.getData(pData[3], 2));
        air_obj.setIon(Util.getData(pData[3], 1));
        air_obj.AC(Util.getData(pData[3], 0));
        air_obj.ACMax(Util.getData(pData[4], 7)  == 0 ? 0 : 2);
        air_obj.dual(Util.getData(pData[4], 6));
        air_obj.setZone(Util.getData(pData[4], 5));
        air_obj.rear(Util.getData(pData[4], 4));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[4], 0, 3));
        if (air_obj.getWind_level()==0){
            air_obj.airPower(0);
        }else {
            air_obj.airPower(1);
        }
        if (pData[2] == 0) {
            air_obj.setLeftTemp(getTemp(pData[5]));
            air_obj.setRightTemp(getTemp(pData[6]));
        } else {
            air_obj.setLeftTemp((pData[2] & 0xFF) + getStr(R.string.hw_haval_air_level));
            air_obj.setLeftTemp((pData[2] & 0xFF) + getStr(R.string.hw_haval_air_level));
        }

        if (CanApp.air_show) {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private void readVACRearInfo(byte[] pData) {
        air_obj_rear.windMode(dealWindMode(Util.getData(pData[2], 7), Util.getData(pData[2], 6)));
        air_obj_rear.autoMode(Util.getData(pData[2], 5));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[2], 0, 3));
        String temp = getTemp(pData[3]);
        air_obj_rear.setLeftTemp(temp);
        air_obj_rear.setRightTemp("Rear");
        if (air_obj_rear.getWind_level()==0){
            air_obj_rear.airPower(0);
        }else {
            air_obj_rear.airPower(1);
        }
        if (CanApp.air_show) {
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020001");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020000");
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020101");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020100");
                }
                break;
            case R.id.air_set_auto:
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020201");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020200");
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020301");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020300");
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020601");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020600");
                }
                break;
            case R.id.air_set_fan_add:
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020B01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020B00");
                }
                break;
            case R.id.air_set_fan_dec:
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020C01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020C00");
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020D01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020D00");
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020E01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020E00");
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020F01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020F00");
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021001");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021000");
                }
                break;
            case R.id.air_set_wind_mode:
            case R.id.air_set_wind_mode_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021101");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021100");
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021501");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021500");
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021701");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021700");
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021B01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021B00");
                }
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021C01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021C00");
                }
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021D01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021D00");
                }
                break;
            case R.id.air_set_ion:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021E01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021E00");
                }
                break;
            case R.id.air_set_zone:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021F01");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021F00");
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8022001");
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8022000");
                }
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    private int dealWindMode(int foot, int head) {
        int data = foot * 10 + head;
        switch (data) {
            case 0:
                return 0;
            case 10:
                return MyContants.WM_DOWN;
            case 1:
                return MyContants.WM_PARALLEL;
            case 11:
                return MyContants.WM_PARALLEL_DOWN;
        }
        return 0;
    }

    private String getTemp(int data) {
        String string = "--";
        if (data == 1) {
            string = "LO";
        } else if (data == 0x39) {
            string = "HI";
        } else {
            float temp;
            if (data > 1 && data < 0x39) {
                temp = 18 + ((data - 1) / 2) * 0.5f;
                string = String.format("%.1f", temp) + "℃";
            } else {
                string = "--";
            }
        }
        return string;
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

    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        byte nEspLow = (byte) (pData[3] & 0xFF);
        byte nEspHigh = pData[2];
        //0x 0B00 （最左） -0x1e00 中间） -0x3100(最右 )
        eps = Util.get2byteToInt(nEspHigh, nEspLow);
        eps = eps - 0x1e00;
        if (eps > 0) {
            direction = -1;
        } else if (eps < 0) {
            eps = -eps;
            direction = 1;
        } else {
            direction = 1;
        }
        if (0x1300 < eps) {
            eps = 0x1300;
        }
        eps = eps * 54 / 0x1300;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    //雷达相关
    //1:紅2 黃3 。藍2。
    //2:紅2 黃3 。藍1。
    //3:紅2 黃3 。
    //4:紅2 黃2 。
    //5:紅2  黃1 。
    //6:紅2
    //7:紅1
    //8:無
    private int GetRadarLevelFormDis(int data) {
        int radarData = 8;
        if (data > 0x6D && data <= 0x7F) {
            radarData = 1;
        } else if (data > 0x5F && data <= 0x6D) {
            radarData = 2;
        } else if (data > 0x51 && data <= 0x5F) {
            radarData = 3;
        } else if (data > 0x43 && data <= 0x51) {
            radarData = 4;
        } else if (data > 0x35 && data <= 0x43) {
            radarData = 5;
        } else if (data > 0x27 && data <= 0x35) {
            radarData = 6;
        } else if (data >= 0x19 && data <= 0x27) {
            radarData = 7;
        } else {
            radarData = 8;
        }
        return radarData;
    }

    private int GetRadarLevelForm0x00(float count ,int data) {
        int radarData = 8;
        if (count>=data){
            if (data == 0x00){
                radarData = 7;
            } else if (data == count) {
                radarData = 8;
            } else {
                radarData = (int) (8- ((data/count)*8));
            }

        }
        return radarData;
    }

    private boolean have0X00Data = false;

    private void readRearRadarInfo(byte[] pData, int size) {
        if (pData[2] == 0x00){
            have0X00Data = true;
            mRadarVedioView.mRearLeft = GetRadarLevelForm0x00((pData[3]&0xff),pData[4]);
            mRadarVedioView.mRearMidLeft = GetRadarLevelForm0x00((pData[3]&0xff),pData[5]);
            mRadarVedioView.mRearMidRight = GetRadarLevelForm0x00((pData[3]&0xff),pData[6]);
            mRadarVedioView.mRearRight = GetRadarLevelForm0x00((pData[3]&0xff),pData[7]);

        }else {
            //有隔条不处理距离
            if (have0X00Data){
                return;
            }
            mRadarVedioView.mRearLeft = GetRadarLevelFormDis(pData[4]);
            mRadarVedioView.mRearMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarVedioView.mRearMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarVedioView.mRearRight = GetRadarLevelFormDis(pData[7]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private void readFrontRadarInfo(byte[] pData, int size) {
        if (pData[2] == 0x00){
            have0X00Data = true;
            mRadarVedioView.mFrontLeft = GetRadarLevelForm0x00((pData[3]&0xff),pData[4]);
            mRadarVedioView.mFrontMidLeft = GetRadarLevelForm0x00((pData[3]&0xff),pData[5]);
            mRadarVedioView.mFrontMidRight = GetRadarLevelForm0x00((pData[3]&0xff),pData[6]);
            mRadarVedioView.mFrontRight = GetRadarLevelForm0x00((pData[3]&0xff),pData[7]);

        }else {
            //有隔条不处理距离
            if (have0X00Data){
                return;
            }
            mRadarVedioView.mFrontLeft = GetRadarLevelFormDis(pData[4]);
            mRadarVedioView.mFrontMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarVedioView.mFrontMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarVedioView.mFrontRight = GetRadarLevelFormDis(pData[7]);
        }


        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    //面板按键信息
    private void readPanelInfo(byte[] pData) {
        //面板旋钮
        if (pData[2] == 0x12) {//tune+
            goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
        } else if (pData[2] == 0x13) {//tune-
            goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
        } else if (pData[2] == 0x10) {//vol+
            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
        } else if (pData[2] == 0x11) {//vol-
            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
        } else {
            //面板按键
            if (pData[3] == 0x01) {//按下
                handlePanelPress(pData[2] & 0xFF);
            } else if (pData[3] == 0x00) {// 释放按键
                handleSWCRelease(mCurrentSWCKeyCode);
            }
        }
    }

    private void handlePanelPress(int keycode) {
        if (mCurrentSWCKeyCode == keycode) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x03:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_AXELA_BUTTON){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x06://<<
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07://>>
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08://set
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0B://sel
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0D:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
//            case 0x10:
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
//            case 0x11:
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x29:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x2A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x2D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
                break;
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x2F:
                if (CanApp.GetInstance().getActivity() != null) {
                    Util.goToFragment(mServiceContext, HW_SettingFragmet.class.getName());
                }
                break;
        }
    }

    @Override
    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车辆设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        if (iSettingItem.getItemTitleRid() == R.string.AutomirrorAngle2) {
            iSettingItem.setItemIndex(which);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_door_lock))) {
            item_door_lock.setItemIndex(which);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_rear_mirror_adj))) {
            item_rear_view_adj.setItemIndex(which);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_lr_mir_adj_angle))) {
            item_left_view_adj_angle.setItemIndex(which);
        }
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_rr_mir_adj_angle))) {
            item_right_view_adj_angle.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

    }

    private final static int SEND_CAR_TYPE = 1;
    Handler msgHandler = new Handler() {
        @Override
        public void handleMessage(android.os.Message msg) {
            switch (msg.what) {
                case SEND_CAR_TYPE:
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18) {
                        SendData(canBusSetCartype, 0x02, 0x04);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GA4_18) {
                        SendData(canBusSetCartype, 0x02, 0x01);
                    } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18_MIX){
                        SendData(canBusSetCartype, 0x02, 0x02);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GE3_18) {
                        SendData(canBusSetCartype, 0x02, 0x03);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19QZ_EV) {
                        SendData(canBusSetCartype, 0x02, 0x05);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
                        SendData(canBusSetCartype, 0x02, 0x0E);
                    }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4) {
                        SendData(canBusSetCartype, 0x02, 0x0F);
                    }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8){
                        SendData(canBusSetCartype, 0x02, 0x10);
                    }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_TRUMPCHI_20AIONS){
                        SendData(canBusSetCartype, 0x02, 0x0A);
                    }

                    msgHandler.removeMessages(SEND_CAR_TYPE);
                    msgHandler.sendEmptyMessageDelayed(SEND_CAR_TYPE, 2000);
                    break;
            }
        }
    };

    @Override
    public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList, ISettingItem settingItem) {
        for (int i = 0; i < itemList.size(); i++) {
            if (settingItem.getItemTitleRid() == 0) {
                if (itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())) {
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }
                }
            } else {
                if (itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }
                }
            }
        }
        if (settingItem.getVisible() == false) {
            return itemList;
        } else {
            itemList.add(settingItem);
            return itemList;
        }
    }

    //-------->Item
    //恢复出厂设置
    ISettingItem item0x00 = null;
    //語言
    ISettingItem item0x01 = null;
    //AUTO 时压缩机状态
    ISettingItem item0x02 = null;
    //auto 室内外循环控制方式
    ISettingItem item0x03 = null;
    //空调舒适曲线设置
    ISettingItem item0x04 = null;
    //驾驶座椅自动加热设置
    ISettingItem item0x05 = null;
    //副驾驶座椅自动加热设置
    ISettingItem item0x06 = null;
    //超速报警
    ISettingItem item0x07 = null;
    //组合仪表报警音量
    ISettingItem item0x08 = null;
    //远程上电时间
    ISettingItem item0x09 = null;
    //远程启动时间
    ISettingItem item0x0A = null;
    //转向模式
    ISettingItem item0x0B = null;
    //遥控解锁
    ISettingItem item0x0C = null;
    //车速上锁
    ISettingItem item0x0D = null;
    //自动解锁
    ISettingItem item0x0E = null;
    //遥控左前窗和天窗
    ISettingItem item0x0F = null;
    //前雨刮维护功能
    ISettingItem item0x10 = null;
    //后雨刮倒档自动刮刷功能
    ISettingItem item0x11 = null;
    //伴我回家
    ISettingItem item0x12 = null;
    //雾灯转向辅助
    ISettingItem item0x13 = null;
    //日间行车灯
    ISettingItem item0x14 = null;
    //自动灯光灵敏度
    ISettingItem item0x15 = null;
    //驾驶位置座椅加热按键命令
    ISettingItem item0x16 = null;
    //副驾驶位置座椅加热按键命令
    ISettingItem item0x17 = null;
    //负离子模式
    ISettingItem item0x18 = null;
    //座椅迎宾功能设置
    ISettingItem item0x19 = null;
    //智能钥匙自动识别座椅位置
    ISettingItem item0x1A = null;
    //外后视镜自动折叠
    ISettingItem item0x1B = null;
    //解锁闭锁提示音
    ISettingItem item0x1C = null;
    //智能主动闭锁
    ISettingItem item0x1D = null;
    //智能主动解锁
    ISettingItem item0x1E = null;
    //外后视镜角度手动调节
    ISettingItem item0x1F = null;
    //外后视镜角度自动调节
    ISettingItem item0x20_1 = null;
    //外后视镜角度自动调节
    ISettingItem item0x20_2 = null;
    //智能迎宾灯
    ISettingItem item0x21 = null;
    //右侧并线辅助
    ISettingItem item0x22 = null;
    //左侧并线辅助
    ISettingItem item0x23 = null;
    //氛围灯控制
    ISettingItem item0x24 = null;
    //空气质量传感器
    ISettingItem item0x25 = null;
    //自动模式风量设置
    ISettingItem item0x26 = null;
    //行李箱感应开启
    ISettingItem item0x27 = null;
    //自动雨刮功能
    ISettingItem item0x28 = null;
    //氛围灯亮度
    ISettingItem item0x29 = null;
    //氛围灯颜色
    ISettingItem item0x2A = null;
    //智能远光灯
    ISettingItem item0x2B = null;
    //无线充电
    ISettingItem item0x2C = null;
    //主动制动辅助
    ISettingItem item0x2D = null;
    //巡航模式
    ISettingItem item0x2E = null;
    //前碰撞预警
    ISettingItem item0x2F = null;
    //前碰撞警告距
    ISettingItem item0x30 = null;
    //车道辅助开关
    ISettingItem item0x31 = null;
    //车道辅助
    ISettingItem item0x32 = null;
    //车身附件：钥匙防忘提醒
    ISettingItem item0x33 = null;
    //低速提示音
    ISettingItem item0x34 = null;
    //锁车自动关窗
    ISettingItem item0x35 = null;
    //雨刮维护模式
    ISettingItem item0x36 = null;
    //大灯延时关闭
    ISettingItem item0x37 = null;
    //记忆当前驾驶模式
    ISettingItem item0x38 = null;
    //P 档退出
    ISettingItem item0x39 = null;
    //转向灯激活全景
    ISettingItem item0x3A = null;
    //解锁通风
    ISettingItem item0x3B = null;
    //空调自干燥
    ISettingItem item0x3C = null;
    //车外行人警示音效
    ISettingItem item_pdtn_warn_sound_effct=new SettingItem();
    //踏板助力模式
    ISettingItem item_pedal_ass_mode=new SettingItem();

    //门锁
    ISettingItem item_door_lock=new SettingItem();
    //后视镜调节
    ISettingItem item_rear_view_adj=new SettingItem();
    //右视镜调节角度
    ISettingItem item_right_view_adj_angle=new SettingItem();
    //左视镜调节角度
    ISettingItem item_left_view_adj_angle=new SettingItem();
    //智能感知系统
    ISettingItem item0x8501 = null;
    //分神提醒
    ISettingItem item0x8502 = null;
    //疲劳检测
    ISettingItem item0x8503 = null;
    //抽烟通风
    ISettingItem item0x8504 = null;
    //通话降音
    ISettingItem item0x8505 = null;
    //视线亮屏
    ISettingItem item0x8506 = null;
    //手势切歌
    ISettingItem item0x8507 = null;
    //便捷寻车
    ISettingItem item0x8508 = null;
    //左前车窗
    ISettingItem item0x8801 = null;
    //右前车窗
    ISettingItem item0x8802 = null;
    //左后车窗
    ISettingItem item0x8803 = null;
    //右后车窗
    ISettingItem item0x8804 = null;
    //天窗
    ISettingItem item0x8805 = null;
    //遮阳帘
    ISettingItem item0x8805_1 = null;
    //电尾门功能
    ISettingItem item0x8806 = null;
    //电尾门
    ISettingItem item0x8807 = null;
    //电尾门打开位置设置
    ISettingItem item0x8808 = null;
    //电尾门打开位置
    ISettingItem item0x8808_1 = null;
    //记忆打开位置
    ISettingItem item0x8809 = null;

    //-------->Menu
    //语言
    ArrayList<ISettingItem> languageList = null;
    IMenuItem languagemenu = null;
    //空调
    ArrayList<ISettingItem> airList = null;
    IMenuItem airmenu = null;
    //座椅辅助
    ArrayList<ISettingItem> auxiliarySeatList = null;
    IMenuItem auxiliarySeatmenu = null;
    //驾驶辅助
    ArrayList<ISettingItem> drivingAssistanceList = null;
    IMenuItem drivingAssistancemenu = null;
    //车身附件
    ArrayList<ISettingItem> bodyAccessoriesceList = null;
    IMenuItem bodyAccessoriescemenu = null;
    //灯光设置
    ArrayList<ISettingItem> lightList = null;
    IMenuItem lightmenu = null;
    //恢复出厂设置
    ArrayList<ISettingItem> restList = null;
    IMenuItem restmenu = null;
    //智能泊车辅助
    ArrayList<ISettingItem> smartParkingAssistList = null;
    IMenuItem smartParkingAssistmenu = null;
    //智能感知系统
    ArrayList<ISettingItem> intelligentSystemList = null;
    IMenuItem intelligentmenu = null;
    //车辆控制命令
    ArrayList<ISettingItem> carSettingList = null;
    IMenuItem carSettingmenu = null;

    private int mLeftFrontWindow = 1;
    private int mLeftFrontWindowValueCurrent = 0;
    private int mRightFrontWindow = 1;
    private int mRightFrontWindowValueCurrent = 0;
    private int mLeftRearWindow = 1;
    private int mLeftRearWindowValueCurrent = 0;
    private int mRightRearWindow = 1;
    private int mRightRearWindowValueCurrent = 0;

    private int mRootValueCurrent = 0;

    private ArrayList<ISettingItem> InitAndaddtoList(ArrayList<ISettingItem> list, ISettingItem item) {
        if (list == null) {
            list = new ArrayList<ISettingItem>();
        }
        list = addToSettingItem(list, item);
        return list;
    }

    private IMenuItem InitAndaddmenu(IMenuItem menu, ArrayList<ISettingItem> mlist, int Rid) {
        if (menu == null) {
            menu = new MenuItem();
            menu.setMenuTitle(getStr(Rid));
            menu.setSettingItem(mlist);
        }
        allMenu = addToMenu(allMenu, menu);
        return menu;
    }

    private void initSetting() {
        //所有设置项新建并配好内容
        newSettingItems();
        //再分车型add设置项
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS5) {
            //车型3
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            lightList = InitAndaddtoList(lightList, item0x21);
            lightList = InitAndaddtoList(lightList, item0x24);
            airList = InitAndaddtoList(airList, item0x26);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            lightList = InitAndaddtoList(lightList, item0x2B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x2C);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2D);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2E);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2F);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x30);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x31);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x32);
            restList = InitAndaddtoList(restList, item0x00);

            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_17_GS3_HI) {
            //车型4
            languageList = InitAndaddtoList(languageList, item0x01);
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            restList = InitAndaddtoList(restList, item0x00);

            languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_GS3) {
            //车型5
            languageList = InitAndaddtoList(languageList, item0x01);
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            airList = InitAndaddtoList(airList, item0x26);

            languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8) {
            //车型6
            languageList = InitAndaddtoList(languageList, item0x01);
            languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
            //
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            airList = InitAndaddtoList(airList, item0x25);
            airList = InitAndaddtoList(airList, item0x26);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            //
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x19);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x1A);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            //
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            //
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x20_1);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x20_2);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x2C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x33);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            //
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            lightList = InitAndaddtoList(lightList, item0x21);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
            //车型7
            restList = InitAndaddtoList(restList, item0x00);
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            lightList = InitAndaddtoList(lightList, item0x21);
            airList = InitAndaddtoList(airList, item0x25);
            airList = InitAndaddtoList(airList, item0x26);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x2C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x34);

            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4) {
            //车型8
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);

            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            lightList = InitAndaddtoList(lightList, item0x21);
            airList = InitAndaddtoList(airList, item0x25);
            airList = InitAndaddtoList(airList, item0x26);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x27);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            lightList = InitAndaddtoList(lightList, item0x2B);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2D);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2E);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2F);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x30);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x31);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x32);

            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x35);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x36);
            lightList = InitAndaddtoList(lightList, item0x37);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x38);
            smartParkingAssistList = InitAndaddtoList(smartParkingAssistList, item0x39);
            smartParkingAssistList = InitAndaddtoList(smartParkingAssistList, item0x3A);
            airList = InitAndaddtoList(airList, item0x3B);
            airList = InitAndaddtoList(airList, item0x3C);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8501);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8502);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8503);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8504);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8505);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8506);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8507);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8508);

            carSettingList = InitAndaddtoList(carSettingList, item0x8801);
            carSettingList = InitAndaddtoList(carSettingList, item0x8802);
            carSettingList = InitAndaddtoList(carSettingList, item0x8803);
            carSettingList = InitAndaddtoList(carSettingList, item0x8804);
            carSettingList = InitAndaddtoList(carSettingList, item0x8805);
            carSettingList = InitAndaddtoList(carSettingList, item0x8805_1);
            carSettingList = InitAndaddtoList(carSettingList, item0x8806);
            carSettingList = InitAndaddtoList(carSettingList, item0x8807);
            carSettingList = InitAndaddtoList(carSettingList, item0x8808);
            carSettingList = InitAndaddtoList(carSettingList, item0x8808_1);
            carSettingList = InitAndaddtoList(carSettingList, item0x8809);

            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            smartParkingAssistmenu = InitAndaddmenu(smartParkingAssistmenu, smartParkingAssistList, R.string.smart_parking_assist);
            intelligentmenu = InitAndaddmenu(intelligentmenu, intelligentSystemList, R.string.intelligent_perception_system);
            carSettingmenu = InitAndaddmenu(carSettingmenu, carSettingList, R.string.vehicle_control);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8) {
            //车型6
            languageList = InitAndaddtoList(languageList, item0x01);

            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            airList = InitAndaddtoList(airList, item0x26);

            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x38);

            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);

            languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
        }if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_22_AIRTREK_EV==CanApp.getCanBusType()) {
            //车型10
            restList = InitAndaddtoList(restList, item0x00);
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_pedal_ass_mode);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            carSettingList = InitAndaddtoList(carSettingList, item_door_lock);
            carSettingList = InitAndaddtoList(carSettingList, item_rear_view_adj);
            carSettingList = InitAndaddtoList(carSettingList, item_right_view_adj_angle);
            carSettingList = InitAndaddtoList(carSettingList, item_left_view_adj_angle);
            airList = InitAndaddtoList(airList, item0x26);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_pedal_ass_mode);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
            carSettingmenu = InitAndaddmenu(carSettingmenu, carSettingList, R.string.vehicle_control);
        }else{
            //没标数字的车型,全部导入
            languageList = InitAndaddtoList(languageList, item0x01);
            airList = InitAndaddtoList(airList, item0x02);
            airList = InitAndaddtoList(airList, item0x03);
            airList = InitAndaddtoList(airList, item0x04);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x08);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x09);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0A);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x11);
            lightList = InitAndaddtoList(lightList, item0x12);
            lightList = InitAndaddtoList(lightList, item0x13);
            lightList = InitAndaddtoList(lightList, item0x14);
            lightList = InitAndaddtoList(lightList, item0x15);
            airList = InitAndaddtoList(airList, item0x18);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x19);
            auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x1A);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1F);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x20_1);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x20_2);
            lightList = InitAndaddtoList(lightList, item0x21);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x22);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x23);
            lightList = InitAndaddtoList(lightList, item0x24);
            airList = InitAndaddtoList(airList, item0x25);
            airList = InitAndaddtoList(airList, item0x26);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x27);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
            lightList = InitAndaddtoList(lightList, item0x29);
            lightList = InitAndaddtoList(lightList, item0x2A);
            lightList = InitAndaddtoList(lightList, item0x2B);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x2C);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2D);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2E);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x2F);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x30);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x31);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x32);
            restList = InitAndaddtoList(restList, item0x00);

            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x35);
            bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x36);
            lightList = InitAndaddtoList(lightList, item0x37);
            drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x38);
            smartParkingAssistList = InitAndaddtoList(smartParkingAssistList, item0x39);
            smartParkingAssistList = InitAndaddtoList(smartParkingAssistList, item0x3A);
            airList = InitAndaddtoList(airList, item0x3B);
            airList = InitAndaddtoList(airList, item0x3C);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8501);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8502);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8503);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8504);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8505);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8506);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8507);
            intelligentSystemList = InitAndaddtoList(intelligentSystemList, item0x8508);

            carSettingList = InitAndaddtoList(carSettingList, item0x8801);
            carSettingList = InitAndaddtoList(carSettingList, item0x8802);
            carSettingList = InitAndaddtoList(carSettingList, item0x8803);
            carSettingList = InitAndaddtoList(carSettingList, item0x8804);
            carSettingList = InitAndaddtoList(carSettingList, item0x8805);
            carSettingList = InitAndaddtoList(carSettingList, item0x8805_1);
            carSettingList = InitAndaddtoList(carSettingList, item0x8806);
            carSettingList = InitAndaddtoList(carSettingList, item0x8807);
            carSettingList = InitAndaddtoList(carSettingList, item0x8808);

            languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
            airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);
            auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);
            drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);
            bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);
            lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
            restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
            smartParkingAssistmenu = InitAndaddmenu(smartParkingAssistmenu, smartParkingAssistList, R.string.smart_parking_assist);
            intelligentmenu = InitAndaddmenu(intelligentmenu, intelligentSystemList, R.string.intelligent_perception_system);
            carSettingmenu = InitAndaddmenu(carSettingmenu, carSettingList, R.string.vehicle_control);
        }
    }

    private void newSettingItems() {
        if (item0x00 == null) {
            item0x00 = new SettingItem();
            Object[][] object =
                    {{R.string.space}
                            , {"830200FF"}};
            item0x00.setItemDialogObject(object);
            item0x00.setItemTitleRid(R.string.Restorefactorysettings);
            item0x00.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        }
        if (item0x01 == null) {
            item0x01 = new SettingItem();
            Object object[][] =
                    {{R.string.Chinese, R.string.English,R.string.Russian,R.string.raise_language_arabic,getStr(R.string.viet),getStr(R.string.tailand),getStr(R.string.Malaysian)}
                            , {"83020101", "83020102","83020103","83020104","83020109","8302010A","8302010B"}};
            item0x01.setItemDialogObject(object);
            item0x01.setItemTitleRid(R.string.Jeep_Language);
            item0x01.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x02 == null) {
            item0x02 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020201", "83020202"}};
            item0x02.setItemDialogObject(object);
            item0x02.setItemTitleRid(R.string.AutoCompress);
            item0x02.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x03 == null) {
            item0x03 = new SettingItem();
            Object object[][] =
                    {{R.string.Auto, R.string.Manual}
                            , {"83020301", "83020302"}};
            item0x03.setItemDialogObject(object);
            item0x03.setItemTitleRid(R.string.AutoCycleMode);
            item0x03.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x04 == null) {
            item0x04 = new SettingItem();
            Object object[][] =
                    {{R.string.Slow2, R.string.Normal, R.string.Fast2}
                            , {"83020401", "83020402", "83020403"}};
            item0x04.setItemDialogObject(object);
            item0x04.setItemTitleRid(R.string.AirComfortSet);
            item0x04.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x05 == null) {
            item0x05 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020501", "83020502"}};
            item0x05.setItemDialogObject(object);
            item0x05.setItemTitleRid(R.string.LeftSeatAutoHot);
            item0x05.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x06 == null) {
            item0x06 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020601", "83020602"}};
            item0x06.setItemDialogObject(object);
            item0x06.setItemTitleRid(R.string.RightSeatAutoHot);
            item0x06.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x07 == null) {
            item0x07 = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830207"}};
            item0x07.setItemDialogObject(object);
            item0x07.setItemTitleRid(R.string.SpeedWarn);
            item0x07.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item0x07.setItemIndexMax(20);
            item0x07.setItemIndexMin(0);
            item0x07.setItemIndexSetup(1);
            item0x07.setItemShowTextSetup(10);
            item0x07.setUnit("km/h");
        }
        if (item0x08 == null) {
            item0x08 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83020801", "83020802", "83020803"}};
            item0x08.setItemDialogObject(object);
            item0x08.setItemTitleRid(R.string.MeterVol);
            item0x08.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x09 == null) {
            item0x09 = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830209"}};
            item0x09.setItemDialogObject(object);
            item0x09.setItemTitleRid(R.string.RemodePowerTime);
            item0x09.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item0x09.setItemIndexMax(30);
            item0x09.setItemIndexMin(0);
            item0x09.setItemIndexSetup(1);
            item0x09.setUnit(getStr(R.string.minute_unit));
        }
        if (item0x0A == null) {
            item0x0A = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"83020A"}};
            item0x0A.setItemDialogObject(object);
            item0x0A.setItemTitleRid(R.string.RemodeStarTime);
            item0x0A.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item0x0A.setItemIndexMax(30);
            item0x0A.setItemIndexMin(0);
            item0x0A.setItemIndexSetup(1);
            item0x0A.setUnit(getStr(R.string.minute_unit));
        }
        if (item0x0B == null) {
            item0x0B = new SettingItem();
            Object object[][] =
                    {{R.string.Sports, R.string.Standard, R.string.Comfort}
                            , {"83020B01", "83020B02", "83020B03"}};
            item0x0B.setItemDialogObject(object);
            item0x0B.setItemTitleRid(R.string.TurnMode);
            item0x0B.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x0C == null) {
            item0x0C = new SettingItem();
            Object object[][] =
                    {{R.string.all_door, R.string.LeftDoor}
                            , {"83020C01", "83020C02"}};
            item0x0C.setItemDialogObject(object);
            item0x0C.setItemTitleRid(R.string.TelecontrolUnlock);
            item0x0C.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x0D == null) {
            item0x0D = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020D01", "83020D02"}};
            item0x0D.setItemDialogObject(object);
            item0x0D.setItemTitleRid(R.string.SpeedLock);
            item0x0D.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x0E == null) {
            item0x0E = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020E01", "83020E02"}};
            item0x0E.setItemDialogObject(object);
            item0x0E.setItemTitleRid(R.string.AutoUnlock);
            item0x0E.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x0F == null) {
            item0x0F = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020F01", "83020F02"}};
            item0x0F.setItemDialogObject(object);
            item0x0F.setItemTitleRid(R.string.TelecontrolWindow);
            item0x0F.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x10 == null) {
            item0x10 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021001", "83021002"}};
            item0x10.setItemDialogObject(object);
            item0x10.setItemTitleRid(R.string.FrontWiper);
            item0x10.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x11 == null) {
            item0x11 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021101", "83021102"}};
            item0x11.setItemDialogObject(object);
            item0x11.setItemTitleRid(R.string.AutoWiper);
            item0x11.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x12 == null) {
            item0x12 = new SettingItem();
            Object object[][] =
                    {{R.string.close, R.string.hw_cq_only_near_light, R.string.hw_cq_fog_light}
                            , {"83021201", "83021202", "83021203"}};
            item0x12.setItemDialogObject(object);
            item0x12.setItemTitleRid(R.string.Welcome);
            item0x12.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x13 == null) {
            item0x13 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021301", "83021302"}};
            item0x13.setItemDialogObject(object);
            item0x13.setItemTitleRid(R.string.FoglampTurn);
            item0x13.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x14 == null) {
            item0x14 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021401", "83021402"}};
            item0x14.setItemDialogObject(object);
            item0x14.setItemTitleRid(R.string.NightLamp);
            item0x14.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x15 == null) {
            item0x15 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83021501", "83021502", "83021503"}};
            item0x15.setItemDialogObject(object);
            item0x15.setItemTitleRid(R.string.AutoLampDensity);
            item0x15.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x16 == null) {
            item0x16 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020501", "83020502"}};
            item0x16.setItemDialogObject(object);
            item0x16.setItemTitleRid(R.string.LeftSeatAutoHot);
            item0x16.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x17 == null) {
            item0x17 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020601", "83020602"}};
            item0x17.setItemDialogObject(object);
            item0x17.setItemTitleRid(R.string.RightSeatAutoHot);
            item0x17.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x18 == null) {
            item0x18 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021801", "83021802"}};
            item0x18.setItemDialogObject(object);
            item0x18.setItemTitleRid(R.string.AnionMode);
            item0x18.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x19 == null) {
            item0x19 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021901", "83021902"}};
            item0x19.setItemDialogObject(object);
            item0x19.setItemTitleRid(R.string.SeatWelcomeFunc);
            item0x19.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1A == null) {
            item0x1A = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021A01", "83021A02"}};
            item0x1A.setItemDialogObject(object);
            item0x1A.setItemTitleRid(R.string.KeyAutoSeat);
            item0x1A.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1B == null) {
            item0x1B = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021B01", "83021B02"}};
            item0x1B.setItemDialogObject(object);
            item0x1B.setItemTitleRid(R.string.OutMirror);
            item0x1B.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1C == null) {
            item0x1C = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021C01", "83021C02"}};
            item0x1C.setItemDialogObject(object);
            item0x1C.setItemTitleRid(R.string.Unlockthelockprompt);
            item0x1C.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1D == null) {
            item0x1D = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021D01", "83021D02"}};
            item0x1D.setItemDialogObject(object);
            item0x1D.setItemTitleRid(R.string.Intelligentactivelocking);
            item0x1D.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1E == null) {
            item0x1E = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021E01", "83021E02"}};
            item0x1E.setItemDialogObject(object);
            item0x1E.setItemTitleRid(R.string.Intelligentactiveunlock);
            item0x1E.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x1F == null) {
            item0x1F = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021F01", "83021F02"}};
            item0x1F.setItemDialogObject(object);
            item0x1F.setItemTitleRid(R.string.ManualmirrorAngle);
            item0x1F.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x20_1 == null) {
            item0x20_1 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022001", "83022002"}};
            item0x20_1.setItemDialogObject(object);
            item0x20_1.setItemTitleRid(R.string.AutomirrorAngle);
            item0x20_1.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x20_2 == null) {
            item0x20_2 = new SettingItem();
            Object object[][] =
                    {{R.string.time_set, R.string.OK, R.string.Cancel}
                            , {"83022003", "83022004", "83022005"}};
            item0x20_2.setItemDialogObject(object);
            item0x20_2.setItemTitleRid(R.string.AutomirrorAngle2);
            item0x20_2.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item0x20_2.setVisible(false);
        }
        if (item0x21 == null) {
            item0x21 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022101", "83022102"}};
            item0x21.setItemDialogObject(object);
            item0x21.setItemTitleRid(R.string.Intelligentwelcomelight);
            item0x21.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x22 == null) {
            item0x22 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022201", "83022202"}};
            item0x22.setItemDialogObject(object);
            item0x22.setItemTitleRid(R.string.rightsideassisted);
            item0x22.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x23 == null) {
            item0x23 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022301", "83022302"}};
            item0x23.setItemDialogObject(object);
            item0x23.setItemTitleRid(R.string.leftsideassisted);
            item0x23.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x24 == null) {
            item0x24 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022401", "83022402"}};
            item0x24.setItemDialogObject(object);
            item0x24.setItemTitleRid(R.string.Ambientlightcontrol);
            item0x24.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x25 == null) {
            item0x25 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83022501", "83022502", "83022503"}};
            item0x25.setItemDialogObject(object);
            item0x25.setItemTitleRid(R.string.hw_gm_air_quality_sensor);
            item0x25.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x26 == null) {
            item0x26 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83022601", "83022602", "83022603"}};
            item0x26.setItemDialogObject(object);
            item0x26.setItemTitleRid(R.string.GMAutoFanSpeed);
            item0x26.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x27 == null) {
            item0x27 = new SettingItem();
            Object object[][] =
                    {{R.string.hw_gm_close, R.string.only_open, R.string.tips_voice_oepn}
                            , {"83022701", "83022702", "83022703"}};
            item0x27.setItemDialogObject(object);
            item0x27.setItemTitleRid(R.string.trunk_sense_open);
            item0x27.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x28 == null) {
            item0x28 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022801", "83022802"}};
            item0x28.setItemDialogObject(object);
            item0x28.setItemTitleRid(R.string.hw_gm_auto_wiper);
            item0x28.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x29 == null) {
            item0x29 = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830229"}};
            item0x29.setItemDialogObject(object);
            item0x29.setItemTitleRid(R.string.hw_chAn_atmos_light);
            item0x29.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1);
            item0x29.setItemIndexMax(8);
            item0x29.setItemIndexMin(1);
            item0x29.setItemIndexSetup(1);
            item0x29.setUnit(getStr(R.string.level));
            item0x29.setItemIndex(1);
        }
        if (item0x2A == null) {
            item0x2A = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"83022A"}};
            item0x2A.setItemDialogObject(object);
            item0x2A.setItemTitleRid(R.string.changan_envlight_color);
            item0x2A.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1);
            item0x2A.setItemIndexMax(32);
            item0x2A.setItemIndexMin(1);
            item0x2A.setItemIndexSetup(1);
            item0x2A.setUnit(" ");
            item0x2A.setItemIndex(1);
        }
        if (item0x2B == null) {
            item0x2B = new SettingItem();
            String[][] str0x2B = {
                    {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022B01", "83022B02"}
            };
            item0x2B.setItemTitle(getStr(R.string.intelligent_high_light));
            item0x2B.setItemDialogStr(str0x2B);
        }
        if (item0x2C == null) {
            item0x2C = new SettingItem();
            String[][] str0x2C = {
                    {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022C01", "83022C02"}
            };
            item0x2C.setItemTitle(getStr(R.string.wireless_charging));
            item0x2C.setItemDialogStr(str0x2C);
        }
        if (item0x2D == null) {
            item0x2D = new SettingItem();
            String[][] str0x2D = {
                    {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022D01", "83022D02"}
            };
            item0x2D.setItemTitle(getStr(R.string.active_braking_system));
            item0x2D.setItemDialogStr(str0x2D);
        }
        if (item0x2E == null) {
            item0x2E = new SettingItem();
            String[][] str0x2E = {
                    {getStr(R.string.auto_adaptive_cruise), getStr(R.string.integrated_cruise)},
                    {"83022E01", "83022E02"}
            };
            item0x2E.setItemTitle(getStr(R.string.cruise_mode));
            item0x2E.setItemDialogStr(str0x2E);
        }
        if (item0x2F == null) {
            item0x2F = new SettingItem();
            String[][] str0x2F = {
                    {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83022F01", "83022F02"}
            };
            item0x2F.setItemTitle(getStr(R.string.front_crash_warning));
            item0x2F.setItemDialogStr(str0x2F);
        }
        if (item0x30 == null) {
            item0x30 = new SettingItem();
            String[][] str0x30 = {
                    {getStr(R.string.Middle), getStr(R.string.near), getStr(R.string.far)},
                    {"83023001", "83023002", "83023003"}
            };
            item0x30.setItemTitle(getStr(R.string.front_crash_warning_distance));
            item0x30.setItemDialogStr(str0x30);
        }
        if (item0x31 == null) {
            item0x31 = new SettingItem();
            String[][] str0x31 = {
                    {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                    {"83023101", "83023102"}
            };
            item0x31.setItemTitle(getStr(R.string.lane_assist_switch));
            item0x31.setItemDialogStr(str0x31);
        }
        if (item0x32 == null) {
            item0x32 = new SettingItem();
            String[][] str0x32 = {
                    {getStr(R.string.turning_assist), getStr(R.string.warn), getStr(R.string.turning_assist_and_warn)},
                    {"83023201", "83023202", "83023203"}
            };
            item0x32.setItemTitle(getStr(R.string.lane_assist));
            item0x32.setItemDialogStr(str0x32);
        }
        if (item0x33 == null) {
            item0x33 = new SettingItem();
            String[][] str0x33 = {
                    {getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)},
                    {"83023301", "83023302"}
            };
            item0x33.setItemTitle(getStr(R.string.car_key_reminder));
            item0x33.setItemDialogStr(str0x33);
        }
        if (item0x34 == null) {
            item0x34 = new SettingItem();
            Object object[][] =
                    {{R.string.soothing, R.string.smart, R.string.surging}
                            , {"83023401", "83023402","83023403"}};
            item0x34.setItemDialogObject(object);
            item0x34.setItemTitleRid(R.string.low_speed_warn_voice);
            item0x34.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x35 == null) {
            item0x35 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023501", "83023502"}};
            item0x35.setItemDialogObject(object);
            item0x35.setItemTitleRid(R.string.close_windows_automatically);
            item0x35.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x36 == null) {
            item0x36 = new SettingItem();
            Object object[][] =
                    {{R.string.ODB_Normal, R.string.air_self_drying}
                            , {"83023601", "83023602"}};
            item0x36.setItemDialogObject(object);
            item0x36.setItemTitleRid(R.string.wiper_maintenance_mode);
            item0x36.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        Object pwse[][] =
                {{R.string.ON,R.string.OFF}
                        , {"83023D01", "83023D02"}};
        item_pdtn_warn_sound_effct.setItemTitle(getStr(R.string.str_pdtn_warn_sound_effct));
        item_pdtn_warn_sound_effct.setItemDialogObject(pwse);
        item_pdtn_warn_sound_effct.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        Object pam[][] =
                {{R.string.ON,R.string.OFF}
                        , {"83023E01", "83023E02"}};
        item_pedal_ass_mode.setItemTitle(getStr(R.string.str_pedal_ass_mode));
        item_pedal_ass_mode.setItemDialogObject(pam);
        item_pedal_ass_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        if (item0x37 == null) {
            item0x37 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023701", "83023702"}};
            item0x37.setItemDialogObject(object);
            item0x37.setItemTitleRid(R.string.delayed_headlight_off);
            item0x37.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x38 == null) {
            item0x38 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023801", "83023802"}};
            item0x38.setItemDialogObject(object);
            item0x38.setItemTitleRid(R.string.Memorize_driving_mode);
            item0x38.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x39 == null) {
            item0x39 = new SettingItem();
            Object object[][] =
                    {{R.string.immediately, R.string.seconds_later_30}
                            , {"83023901", "83023902"}};
            item0x39.setItemDialogObject(object);
            item0x39.setItemTitleRid(R.string.p_exit);
            item0x39.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x3A == null) {
            item0x3A = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023A01", "83023A02"}};
            item0x3A.setItemDialogObject(object);
            item0x3A.setItemTitleRid(R.string.signal_activate_panorama);
            item0x3A.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x3B == null) {
            item0x3B = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023B01", "83023B02"}};
            item0x3B.setItemDialogObject(object);
            item0x3B.setItemTitleRid(R.string.unlock_ventilation);
            item0x3B.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x3C == null) {
            item0x3C = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"83023C01", "83023C02"}};
            item0x3C.setItemDialogObject(object);
            item0x3C.setItemTitleRid(R.string.air_self_drying);
            item0x3C.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8501 == null) {
            item0x8501 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020101","85020102"}};
            item0x8501.setItemDialogObject(object);
            item0x8501.setItemTitleRid(R.string.intelligent_perception_system);
            item0x8501.setItemIndex(1);
            item0x8501.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8502 == null) {
            item0x8502 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020201","85020202"}};
            item0x8502.setItemDialogObject(object);
            item0x8502.setItemTitleRid(R.string.distraction_reminder);
            item0x8502.setItemIndex(1);
            item0x8502.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8503 == null) {
            item0x8503 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020301","85020302"}};
            item0x8503.setItemDialogObject(object);
            item0x8503.setItemTitleRid(R.string.fatigue_testing);
            item0x8503.setItemIndex(1);
            item0x8503.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8504 == null) {
            item0x8504 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020401","85020402"}};
            item0x8504.setItemDialogObject(object);
            item0x8504.setItemTitleRid(R.string.smoking_and_ventilation);
            item0x8504.setItemIndex(1);
            item0x8504.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8505 == null) {
            item0x8505 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020501","85020502"}};
            item0x8505.setItemDialogObject(object);
            item0x8505.setItemTitleRid(R.string.call_drop);
            item0x8505.setItemIndex(1);
            item0x8505.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8506 == null) {
            item0x8506 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020601","85020602"}};
            item0x8506.setItemDialogObject(object);
            item0x8506.setItemTitleRid(R.string.sight_bright_screen);
            item0x8506.setItemIndex(1);
            item0x8506.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8507 == null) {
            item0x8507 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020701","85020702"}};
            item0x8507.setItemDialogObject(object);
            item0x8507.setItemTitleRid(R.string.gesture_cut_song);
            item0x8507.setItemIndex(1);
            item0x8507.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8508 == null) {
            item0x8508 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF}
                            , {"85020801","85020802"}};
            item0x8508.setItemDialogObject(object);
            item0x8508.setItemTitleRid(R.string.convenient_car_search);
            item0x8508.setItemIndex(1);
            item0x8508.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8801 == null) {
            item0x8801 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF,R.string.kmrODB_windowup,R.string.kmrODB_windowdown}
                            , {"88020102","88020103","8802010D","8802010E"}};
            item0x8801.setItemDialogObject(object);
            item0x8801.setItemIndex(mLeftFrontWindow);
            item0x8801.setItemTitleRid(R.string.left_front_window);
            item0x8801.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        Object door_lock[][] =
                {{R.string.ON,R.string.OFF}
                        , {"88020901","88020902"}};
        item_door_lock.setItemTitle(getStr(R.string.str_door_lock));
        item_door_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        item_door_lock.setItemDialogObject(door_lock);
        Object rear_view_adj[][] =
                {{R.string.str_collapse_all,R.string.str_expand_all}
                        , {"88020A01","88020A02"}};
        item_rear_view_adj.setItemTitle(getStr(R.string.str_rear_mirror_adj));
        item_rear_view_adj.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        item_rear_view_adj.setItemDialogObject(rear_view_adj);
        Object left_view_adj_angle[][] =
                {{R.string.raise_peugeot_up,R.string.raise_peugeot_down,R.string.raise_peugeot_left,R.string.raise_peugeot_right}
                        , {"88020B01","88020B02","88020B03","88020B04"}};
        item_left_view_adj_angle.setItemTitle(getStr(R.string.str_lr_mir_adj_angle));
        item_left_view_adj_angle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        item_left_view_adj_angle.setItemDialogObject(left_view_adj_angle);
        Object right_view_adj_angle[][] =
                {{R.string.raise_peugeot_up,R.string.raise_peugeot_down,R.string.raise_peugeot_left,R.string.raise_peugeot_right}
                        , {"88020B01","88020B02","88020B03","88020B04"}};
        item_right_view_adj_angle.setItemTitle(getStr(R.string.str_rr_mir_adj_angle));
        item_right_view_adj_angle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        item_right_view_adj_angle.setItemDialogObject(right_view_adj_angle);

        if (item0x8802 == null) {
            item0x8802 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF,R.string.kmrODB_windowup,R.string.kmrODB_windowdown}
                            , {"88020202","88020203","8802020D","8802020E"}};
            item0x8802.setItemDialogObject(object);
            item0x8802.setItemIndex(mRightFrontWindow);
            item0x8802.setItemTitleRid(R.string.right_front_window);
            item0x8802.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8803 == null) {
            item0x8803 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF,R.string.kmrODB_windowup,R.string.kmrODB_windowdown}
                            , {"88020302","88020303","8802030D","8802030E"}};
            item0x8803.setItemDialogObject(object);
            item0x8803.setItemIndex(mLeftRearWindow);
            item0x8803.setItemTitleRid(R.string.left_rear_window);
            item0x8803.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8804 == null) {
            item0x8804 = new SettingItem();
            Object object[][] =
                    {{R.string.ON,R.string.OFF,R.string.kmrODB_windowup,R.string.kmrODB_windowdown}
                            , {"88020402","88020403","8802040D","8802040E"}};
            item0x8804.setItemDialogObject(object);
            item0x8804.setItemIndex(mRightRearWindow);
            item0x8804.setItemTitleRid(R.string.right_rear_window);
            item0x8804.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8805 == null) {
            item0x8805 = new SettingItem();
            Object object[][] =
                    {{R.string.bnr_jp_pause, R.string.open_skylight,R.string.close_skylight, R.string.ventilate
                            , R.string.open_car_window, R.string.close_car_window}
                            , {"88020501","88020502","88020503","88020504"
                            ,"88020511","88020512",}};

            item0x8805.setItemDialogObject(object);
            item0x8805.setItemTitleRid(R.string.skylight);
            item0x8805.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8805_1 == null) {
            item0x8805_1 = new SettingItem();
            Object object[][] =
                    {{R.string.open_sunshade,R.string.closed_sunshade}
                            , {"88020505","88020506"}};
            item0x8805_1.setItemDialogObject(object);
            item0x8805_1.setItemIndex(1);
            item0x8805_1.setItemTitleRid(R.string.sunshade);
            item0x8805_1.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8806 == null) {
            item0x8806 = new SettingItem();
            Object object[][] =
                    {{R.string.OFF,R.string.ON}
                            , {"88020602","88020601"}};
            item0x8806.setItemDialogObject(object);
            item0x8806.setItemTitleRid(R.string.electric_tailgate_function);
            item0x8806.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8807 == null) {
            item0x8807 = new SettingItem();
            Object object[][] =
                    {{R.string.OFF,R.string.ON}
                            , {"88020702","88020701"}};
            item0x8807.setItemDialogObject(object);
            item0x8807.setItemTitleRid(R.string.electric_door);
            item0x8807.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item0x8808 == null) {
            item0x8808 = new SettingItem();
            Object object[][] =
                    {{R.string.clean_position,R.string.remember_position}
                            , {"88020802","88020801"}};
            item0x8808.setItemDialogObject(object);
            item0x8808.setItemTitleRid(R.string.electric_open_position_set);
            item0x8808.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        if (item0x8808_1 == null) {
            item0x8808_1 = new SettingItem();
            Object object[][] =
                    {{R.string.all_of}
                            , {"0"}};
            item0x8808_1.setItemDialogObject(object);
            item0x8808_1.setItemTitleRid(R.string.electric_open_position);
            item0x8808_1.setItemType(MyContants.SETTING_NO_DIALOG);
        }
        if (item0x8809 == null) {
            item0x8809 = new SettingItem();
            Object object[][] =
                    {{R.string.all_of}
                            , {"0"}};
            item0x8809.setItemDialogObject(object);
            item0x8809.setItemTitleRid(R.string.memory_open_position);
            item0x8809.setItemType(MyContants.SETTING_NO_DIALOG);
        }
    }

    private void ReadSetting(byte[] data, int size) {
        if(data[0] == 0x52) {
            switch (data[2]) {
                case 0x01:
                    if (item0x01 != null) {
                        item0x01.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x01.setVisible(true);
                    }
                    break;
                case 0x02:
                    if (item0x02 != null) {
                        item0x02.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x02.setVisible(true);
                    }
                    break;
                case 0x03:
                    if (item0x03 != null) {
                        item0x03.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x03.setVisible(true);
                    }
                    break;
                case 0x04:
                    if (item0x04 != null) {
                        item0x04.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x04.setVisible(true);
                    }
                    break;
                case 0x05:
                    if (item0x05 != null) {
                        item0x05.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x05.setVisible(true);
                    }
                    break;
                case 0x06:
                    if (item0x06 != null) {
                        item0x06.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x06.setVisible(true);
                    }
                    break;
                case 0x07:
                    if (item0x07 != null) {
                        item0x07.setItemIndex(data[3]);
                        item0x07.setVisible(true);
                    }
                    break;
                case 0x08:
                    if (item0x08 != null) {
                        item0x08.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x08.setVisible(true);
                    }
                    break;
                case 0x09:
                    if (item0x09 != null) {
                        item0x09.setItemIndex(data[3]);
                        item0x09.setVisible(true);
                    }
                    break;
                case 0x0A:
                    if (item0x0A != null) {
                        item0x0A.setItemIndex(data[3]);
                        item0x0A.setVisible(true);
                    }
                    break;
                case 0x0B:
                    if (item0x0B != null) {
                        item0x0B.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x0B.setVisible(true);
                    }
                    break;
                case 0x0C:
                    if (item0x0C != null) {
                        item0x0C.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x0C.setVisible(true);
                    }
                    break;
                case 0x0D:
                    if (item0x0D != null) {
                        item0x0D.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x0D.setVisible(true);
                    }
                    break;
                case 0x0E:
                    if (item0x0E != null) {
                        item0x0E.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x0E.setVisible(true);
                    }
                    break;
                case 0x0F:
                    if (item0x0F != null) {
                        item0x0F.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x0F.setVisible(true);
                    }
                    break;
                case 0x10:
                    if (item0x10 != null) {
                        item0x10.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x10.setVisible(true);
                    }
                    break;
                case 0x11:
                    if (item0x11 != null) {
                        item0x11.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x11.setVisible(true);
                    }
                    break;
                case 0x12:
                    if (item0x12 != null) {
                        item0x12.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x12.setVisible(true);
                    }
                    break;
                case 0x13:
                    if (item0x13 != null) {
                        item0x13.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x13.setVisible(true);
                    }
                    break;
                case 0x14:
                    if (item0x14 != null) {
                        item0x14.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x14.setVisible(true);
                    }
                    break;
                case 0x15:
                    if (item0x15 != null) {
                        item0x15.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x15.setVisible(true);
                    }
                    break;
                case 0x16:
                    air_obj.leftChairHeat(data[3]);
                    mCanbusData.setRefreshType(CanBaseData.CanAirType);
                    NotifyUI(mCanbusData, 1);

                    int value = data[3] & 0xff;
                    if(value == 0){
                       mVBData.buttonText.set(0 , getStr(R.string.GolfLeftseatheating) + " " + getStr(R.string.hw_gm_close));
                    }else if(value == 1){
                        mVBData.buttonText.set(0 , getStr(R.string.GolfLeftseatheating) + " " + getStr(R.string.hw_one_level));
                    }else if(value == 2){
                        mVBData.buttonText.set(0 , getStr(R.string.GolfLeftseatheating) + " " + getStr(R.string.hw_two_level));
                    }else {
                        mVBData.buttonText.set(0 , getStr(R.string.GolfLeftseatheating) + " " + getStr(R.string.hw_three_level));
                    }

                    mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
                    NotifyUI(mCanbusData, 0);
                    break;
                case 0x17:
                    air_obj.rightChairHeat(data[3]);
                    mCanbusData.setRefreshType(CanBaseData.CanAirType);
                    NotifyUI(mCanbusData, 1);

                    int value2 = data[3] & 0xff;
                    if(value2 == 0){
                        mVBData.buttonText.set(1 , getStr(R.string.GolfRightseatheating) + " " + getStr(R.string.hw_gm_close));
                    }else if(value2 == 1){
                        mVBData.buttonText.set(1 , getStr(R.string.GolfRightseatheating) + " " + getStr(R.string.hw_one_level));
                    }else if(value2 == 2){
                        mVBData.buttonText.set(1 , getStr(R.string.GolfRightseatheating) + " " + getStr(R.string.hw_two_level));
                    }else {
                        mVBData.buttonText.set(1 , getStr(R.string.GolfRightseatheating) + " " + getStr(R.string.hw_three_level));
                    }
                    mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
                    NotifyUI(mCanbusData, 0);
                    break;
                case 0x18:
                    if (item0x18 != null) {
                        item0x18.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x18.setVisible(true);
                    }
                    break;
                case 0x19:
                    if (item0x19 != null) {
                        item0x19.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x19.setVisible(true);
                    }
                    break;
                case 0x1A:
                    if (item0x1A != null) {
                        item0x1A.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1A.setVisible(true);
                    }
                    break;
                case 0x1B:
                    if (item0x1B != null) {
                        item0x1B.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1B.setVisible(true);
                    }
                    break;
                case 0x1C:
                    if (item0x1C != null) {
                        item0x1C.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1C.setVisible(true);
                    }
                    break;
                case 0x1D:
                    if (item0x1D != null) {
                        item0x1D.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1D.setVisible(true);
                    }
                    break;
                case 0x1E:
                    if (item0x1E != null) {
                        item0x1E.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1E.setVisible(true);
                    }
                    break;
                case 0x1F:
                    if (item0x1F != null) {
                        item0x1F.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x1F.setVisible(true);
                    }
                    break;
                case 0x20:
                    if (item0x20_1 != null && item0x20_2 != null) {
                        item0x20_1.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x20_1.setVisible(true);
                        if (data[3] == 1) {
                            item0x20_2.setVisible(true);
                        } else {
                            item0x20_2.setVisible(false);
                        }
                        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x20_2);
                    }
                    break;
                case 0x21:
                    if (item0x21 != null) {
                        item0x21.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x21.setVisible(true);
                    }
                    break;
                case 0x22:
                    if (item0x22 != null) {
                        item0x22.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x22.setVisible(true);
                    }
                    break;
                case 0x23:
                    if (item0x23 != null) {
                        item0x23.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x23.setVisible(true);
                    }
                    break;
                case 0x24:
                    if (item0x24 != null) {
                        item0x24.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x24.setVisible(true);
                    }
                    break;
                case 0x25:
                    if (item0x25 != null) {
                        item0x25.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x25.setVisible(true);
                    }
                    break;
                case 0x26:
                    if (item0x26 != null) {
                        item0x26.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x26.setVisible(true);
                    }
                    break;
                case 0x27:
                    if (item0x27 != null) {
                        item0x27.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x27.setVisible(true);
                    }
                    break;
                case 0x28:
                    if (item0x28 != null) {
                        item0x28.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x28.setVisible(true);
                    }
                    break;
                case 0x29:
                    if (item0x29 != null) {
                        item0x29.setItemIndex(data[3] + 1);
                        item0x29.setVisible(true);
                    }
                    break;
                case 0x2A:
                    if (item0x2A != null) {
                        item0x2A.setItemIndex(data[3] + 1);
                        item0x2A.setVisible(true);
                    }
                    break;
                case 0x2B:
                    if (item0x2B != null) {
                        item0x2B.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x2B.setVisible(true);
                    }
                    break;
                case 0x2C:
                    if (item0x2C != null) {
                        item0x2C.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x2C.setVisible(true);
                    }
                    break;
                case 0x2D:
                    if (item0x2D != null) {
                        item0x2D.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x2D.setVisible(true);
                    }
                    break;
                case 0x2E:
                    if (item0x2E != null) {
                        item0x2E.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x2E.setVisible(true);
                    }
                    break;
                case 0x2F:
                    if (item0x2F != null) {
                        item0x2F.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x2F.setVisible(true);
                    }
                    break;
                case 0x30:
                    if (item0x30 != null) {
                        item0x30.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x30.setVisible(true);
                    }
                    break;
                case 0x31:
                    if (item0x31 != null) {
                        item0x31.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x31.setVisible(true);
                    }
                    break;
                case 0x32:
                    if (item0x32 != null) {
                        item0x32.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x32.setVisible(true);
                    }
                    break;
                case 0x33:
                    if (item0x33 != null) {
                        item0x33.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                        item0x33.setVisible(true);
                    }
                    break;
                case 0x34:
                    if (item0x34 != null) {
                        item0x34.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x35:
                    if (item0x35 != null) {
                        item0x35.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x36:
                    if (item0x36 != null) {
                        item0x36.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x37:
                    if (item0x37 != null) {
                        item0x37.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x38:
                    if (item0x38 != null) {
                        item0x38.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x39:
                    if (item0x39 != null) {
                        item0x39.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x3A:
                    if (item0x3A != null) {
                        item0x3A.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x3B:
                    if (item0x3B != null) {
                        item0x3B.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                case 0x3C:
                    if (item0x3C != null) {
                        item0x3C.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                    }
                    break;
                default:
                    break;
            }
        }else if(data[0] == 0x55){
            switch (data[2]) {
                case 0x01:
                    item0x8501.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x02:
                    item0x8502.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x03:
                    item0x8503.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x04:
                    item0x8504.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x05:
                    item0x8505.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x06:
                    item0x8506.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x07:
                    item0x8507.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                case 0x08:
                    item0x8508.setItemIndex(Util.get1byteToShort(data[3]) -1);
                    break;
                default:
                    break;
            }
        }else if(data[0] == 0x58){
            mRightFrontWindowValueCurrent = Util.get1byteToShort(data[2]);
            String  mWindowStatu = getStr(R.string.all_of);//all_of,totally_open
            if(mRightFrontWindowValueCurrent == 0){
                mWindowStatu = getStr(R.string.all_of);
                item0x8802.setItemIndex(1);
            } else if(mRightFrontWindowValueCurrent == 100){
                mWindowStatu = getStr(R.string.totally_open);
                item0x8802.setItemIndex(0);
            } else{
                mWindowStatu = mRightFrontWindowValueCurrent + " %";
            }
            item0x8802.setItemStringEx(mWindowStatu);

            mRightRearWindowValueCurrent = Util.get1byteToShort(data[3]);
            if(mRightRearWindowValueCurrent == 0){
                mWindowStatu = getStr(R.string.all_of);
                item0x8804.setItemIndex(1);
            } else if(mRightRearWindowValueCurrent == 100){
                mWindowStatu = getStr(R.string.totally_open);
                item0x8804.setItemIndex(0);
            }else{
                mWindowStatu = mRightRearWindowValueCurrent + " %";
            }
            item0x8804.setItemStringEx(mWindowStatu);

            mLeftFrontWindowValueCurrent = Util.get1byteToShort(data[4]);
            if(mLeftFrontWindowValueCurrent == 0){
                mWindowStatu = getStr(R.string.all_of);
                item0x8801.setItemIndex(1);
            } else if(mLeftFrontWindowValueCurrent == 100){
                mWindowStatu = getStr(R.string.totally_open);
                item0x8801.setItemIndex(0);
            }else{
                mWindowStatu = mLeftFrontWindowValueCurrent + " %";
            }
            item0x8801.setItemStringEx(mWindowStatu);

            mLeftRearWindowValueCurrent = Util.get1byteToShort(data[5]);
            if(mLeftRearWindowValueCurrent == 0){
                mWindowStatu = getStr(R.string.all_of);
                item0x8803.setItemIndex(1);
            } else if(mLeftRearWindowValueCurrent == 100){
                mWindowStatu = getStr(R.string.totally_open);
                item0x8803.setItemIndex(0);
            }else{
                mWindowStatu = mLeftRearWindowValueCurrent + " %";
            }
            item0x8803.setItemStringEx(mWindowStatu);

            if(Util.get1byteToShort(data[6]) == 0x00) {
                item0x8805.setItemStringEx(getStr(R.string.OFF));
                item0x8805.setItemIndex(2);
            }else if(Util.get1byteToShort(data[6]) == 0x01){
                item0x8805.setItemStringEx(getStr(R.string.ON));
                item0x8805.setItemIndex(1);
            }else if(Util.get1byteToShort(data[6]) == 0x02){
                item0x8805.setItemStringEx(getStr(R.string.ventilate_open));
                item0x8805.setItemIndex(3);
            }else if(Util.get1byteToShort(data[6]) == 0x03){
                item0x8805.setItemStringEx(getStr(R.string.opening_skylight));
            }else if(Util.get1byteToShort(data[6]) == 0x04){
                item0x8805.setItemStringEx(getStr(R.string.closeing_skylight));
            }

            if(Util.get1byteToShort(data[7]) == 0x00) {
                item0x8805_1.setItemStringEx(getStr(R.string.OFF));
                item0x8805_1.setItemIndex(1);
            }else if(Util.get1byteToShort(data[7]) == 0x01){
                item0x8805_1.setItemStringEx(getStr(R.string.ON));
                item0x8805_1.setItemIndex(0);
            }else if(Util.get1byteToShort(data[7]) == 0x03){
                item0x8805_1.setItemStringEx(getStr(R.string.opening_sunshade));
            }else if(Util.get1byteToShort(data[7]) == 0x04){
                item0x8805_1.setItemStringEx(getStr(R.string.closeing_sunshade));
            }
            item0x8806.setItemIndex(Util.getData(data[8],0));
            item0x8807.setItemIndex(Util.getData(data[8],1));
            item0x8808.setItemIndex(Util.getData(data[8],2));

            mRootValueCurrent = Util.get1byteToShort(data[9]);
            String  mRootStatu = getStr(R.string.all_of);//all_of,totally_open
            if(mRootValueCurrent == 0){
                mRootStatu = getStr(R.string.all_of);
            } else if(mRootValueCurrent == 100){
                mRootStatu = getStr(R.string.totally_open);
            } else{
                mRootStatu = mRootValueCurrent + " %";
            }
            item0x8808_1.setItemStringEx(mRootStatu);

            item0x8809.setItemStringEx(Util.get1byteToShort(data[10])+"%");
            mRootValueCurrent = Util.get1byteToShort(data[10]);
            if(mRootValueCurrent == 0){
                mRootStatu = getStr(R.string.all_of);
            } else if(mRootValueCurrent == 100){
                mRootStatu = getStr(R.string.totally_open);
            } else{
                mRootStatu = mRootValueCurrent + " %";
            }
            item0x8809.setItemStringEx(mRootStatu);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    //车型数据
    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        byte[] pData = new byte[255];
        int len = 0;
        switch (wParam) {
            case canBusSource:
                break;
            case canBusSomeDataRequest:
                pData[0] = (byte) 0x90;
                pData[1] = 0x02;
                pData[2] = (byte) lParamH;
                pData[3] = 0;
                len = 4;
                break;
            case canBusSetCartype:
                pData[0] = (byte) 0xEE;
                pData[1] = 0x02;
                pData[2] = (byte) lParamH;
                pData[3] = (byte) lParamL;
                len = 4;
                break;
        }
        if (len == 0) {
            return false;
        }
        sendCmdToCan(pData, len);
        return true;
    }

    //全景与触摸坐标
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    //全景响应
    private ImageButton imgv = null;
    private ScrollView layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_22_GS4) {
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.backcar_button1://上箭头
                        sendStringCmd("C90401010000");
                        break;
                    case R.id.backcar_button2://下箭头
                        sendStringCmd("C90401020000");
                        break;
                    case R.id.backcar_button3://左箭头
                        sendStringCmd("C90401030000");
                        break;
                    case R.id.backcar_button4://右箭头
                        sendStringCmd("C90401040000");
                        break;
                    case R.id.backcar_button5://OK
                        sendStringCmd("C90401050000");
                        break;
                    case R.id.backcar_button6://垂直泊车
                        sendStringCmd("C90401060000");
                        break;
                    case R.id.backcar_button7://水平泊车
                        sendStringCmd("C90401070000");
                        break;
                    case R.id.backcar_button8://2D/返回
                        sendStringCmd("C90401080000");
                        break;
                    case R.id.btn_hide_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    case R.id.btn_show_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    case R.id.camera_close:
                        handle360Video(false);
                        sendStringCmd("C90401000000");
                        break;
                    case R.id.mute_switch:
                        break;
                    default:
                        break;
                }
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4) {
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.crtl_360_front:
                        sendStringCmd("C70101");
                        break;
                    case R.id.crtl_360_rear:
                        sendStringCmd("C70102");
                        break;
                    case R.id.crtl_360_left:
                        sendStringCmd("C70103");
                        break;
                    case R.id.crtl_360_right:
                        sendStringCmd("C70104");
                        break;
                    case R.id.crtl_360_left_right:
                        sendStringCmd("C70105");
                        break;
                    default:
                        break;
                }
            } else if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_19QZ_EV) {
                byte[] data = new byte[3];
                data[0] = (byte) 0xA7;
                data[1] = 0x01;
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.camera_close:
                        handle360Video(false);
                        //
                        data[2] = 0x00;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_front:
                        data[2] = 0x01;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_rear:
                        data[2] = 0x02;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_left:
                        data[2] = 0x07;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_right:
                        data[2] = 0x08;
                        sendCmdToCan(data, data.length);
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
            }

            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    private static final int TOAST_MSG = 3;
    @SuppressLint("HandlerLeak")
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case TOAST_MSG:
                    break;
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl = null;

                    imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    break;
            }
        }
    };

    //车门信息
    int old_door_data;

    private void ReadCarDoorInfo(byte[] pData, int size) {
        mDoorView.mFrontRight = Util.getData(pData[2], 7);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mFront = Util.getData(pData[2], 2);

        int nIsHasOneOpen = mDoorView.mFront
                + mDoorView.mRear + mDoorView.mFrontLeft
                + mDoorView.mFrontRight + mDoorView.mRearLeft
                + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    //20款传祺GM8初始化设置项,仅协议标注①的
    private void initSetting20GM8() {
        //语言设置
        if (item0x01 == null) {
            item0x01 = new SettingItem();
            Object object[][] =
                    {{R.string.Chinese, R.string.English}
                            , {"83020101", "83020102"}};
            item0x01.setItemDialogObject(object);
            item0x01.setItemTitleRid(R.string.Jeep_Language);
            item0x01.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        languageList = InitAndaddtoList(languageList, item0x01);
        languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);
        //空调设置
        if (item0x03 == null) {
            item0x03 = new SettingItem();
            Object object[][] =
                    {{R.string.Auto, R.string.Manual}
                            , {"83020301", "83020302"}};
            item0x03.setItemDialogObject(object);
            item0x03.setItemTitleRid(R.string.AutoCycleMode);
            item0x03.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item0x03);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item0x04 == null) {
            item0x04 = new SettingItem();
            Object object[][] =
                    {{R.string.Slow2, R.string.Normal, R.string.Fast2}
                            , {"83020401", "83020402", "83020403"}};
            item0x04.setItemDialogObject(object);
            item0x04.setItemTitleRid(R.string.AirComfortSet);
            item0x04.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item0x04);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item0x25 == null) {
            item0x25 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83022501", "83022502", "83022503"}};
            item0x25.setItemDialogObject(object);
            item0x25.setItemTitleRid(R.string.hw_gm_air_quality_sensor);
            item0x25.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item0x25);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        //座椅设置
        if (item0x05 == null) {
            item0x05 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020501", "83020502"}};
            item0x05.setItemDialogObject(object);
            item0x05.setItemTitleRid(R.string.LeftSeatAutoHot);
            item0x05.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x05);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        if (item0x06 == null) {
            item0x06 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020601", "83020602"}};
            item0x06.setItemDialogObject(object);
            item0x06.setItemTitleRid(R.string.RightSeatAutoHot);
            item0x06.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item0x06);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        //驾驶辅助
        if (item0x07 == null) {
            item0x07 = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830207"}};
            item0x07.setItemDialogObject(object);
            item0x07.setItemTitleRid(R.string.SpeedWarn);
            item0x07.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item0x07.setItemIndexMax(20);
            item0x07.setItemIndexMin(0);
            item0x07.setItemIndexSetup(1);
            item0x07.setItemShowTextSetup(10);
            item0x07.setUnit("km/h");
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x07);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item0x0B == null) {
            item0x0B = new SettingItem();
            Object object[][] =
                    {{R.string.Sports, R.string.Standard, R.string.Comfort}
                            , {"83020B01", "83020B02", "83020B03"}};
            item0x0B.setItemDialogObject(object);
            item0x0B.setItemTitleRid(R.string.TurnMode);
            item0x0B.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item0x0B);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        //车身附件
        if (item0x0C == null) {
            item0x0C = new SettingItem();
            Object object[][] =
                    {{R.string.all_door, R.string.LeftDoor}
                            , {"83020C01", "83020C02"}};
            item0x0C.setItemDialogObject(object);
            item0x0C.setItemTitleRid(R.string.TelecontrolUnlock);
            item0x0C.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0C);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x0E == null) {
            item0x0E = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020E01", "83020E02"}};
            item0x0E.setItemDialogObject(object);
            item0x0E.setItemTitleRid(R.string.AutoUnlock);
            item0x0E.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0E);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x0F == null) {
            item0x0F = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020F01", "83020F02"}};
            item0x0F.setItemDialogObject(object);
            item0x0F.setItemTitleRid(R.string.TelecontrolWindow);
            item0x0F.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x0F);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x10 == null) {
            item0x10 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021001", "83021002"}};
            item0x10.setItemDialogObject(object);
            item0x10.setItemTitleRid(R.string.FrontWiper);
            item0x10.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x10);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x1B == null) {
            item0x1B = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021B01", "83021B02"}};
            item0x1B.setItemDialogObject(object);
            item0x1B.setItemTitleRid(R.string.OutMirror);
            item0x1B.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1B);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x1C == null) {
            item0x1C = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021C01", "83021C02"}};
            item0x1C.setItemDialogObject(object);
            item0x1C.setItemTitleRid(R.string.Unlockthelockprompt);
            item0x1C.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1C);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x1D == null) {
            item0x1D = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021D01", "83021D02"}};
            item0x1D.setItemDialogObject(object);
            item0x1D.setItemTitleRid(R.string.Intelligentactivelocking);
            item0x1D.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1D);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x1E == null) {
            item0x1E = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021E01", "83021E02"}};
            item0x1E.setItemDialogObject(object);
            item0x1E.setItemTitleRid(R.string.Intelligentactiveunlock);
            item0x1E.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x1E);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x27 == null) {
            item0x27 = new SettingItem();
            Object object[][] =
                    {{R.string.hw_gm_close, R.string.only_open, R.string.tips_voice_oepn}
                            , {"83022701", "83022702", "83022703"}};
            item0x27.setItemDialogObject(object);
            item0x27.setItemTitleRid(R.string.trunk_sense_open);
            item0x27.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x27);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item0x28 == null) {
            item0x28 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022801", "83022802"}};
            item0x28.setItemDialogObject(object);
            item0x28.setItemTitleRid(R.string.hw_gm_auto_wiper);
            item0x28.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item0x28);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        //灯光控制
        if (item0x12 == null) {
            item0x12 = new SettingItem();
            Object object[][] =
                    {{R.string.close, R.string.hw_cq_only_near_light, R.string.hw_cq_fog_light}
                            , {"83021201", "83021202", "83021203"}};
            item0x12.setItemDialogObject(object);
            item0x12.setItemTitleRid(R.string.Welcome);
            item0x12.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = InitAndaddtoList(lightList, item0x12);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x14 == null) {
            item0x14 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021401", "83021402"}};
            item0x14.setItemDialogObject(object);
            item0x14.setItemTitleRid(R.string.NightLamp);
            item0x14.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = InitAndaddtoList(lightList, item0x14);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x15 == null) {
            item0x15 = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83021501", "83021502", "83021503"}};
            item0x15.setItemDialogObject(object);
            item0x15.setItemTitleRid(R.string.AutoLampDensity);
            item0x15.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = InitAndaddtoList(lightList, item0x15);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x21 == null) {
            item0x21 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022101", "83022102"}};
            item0x21.setItemDialogObject(object);
            item0x21.setItemTitleRid(R.string.Intelligentwelcomelight);
            item0x21.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = InitAndaddtoList(lightList, item0x21);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x24 == null) {
            item0x24 = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022401", "83022402"}};
            item0x24.setItemDialogObject(object);
            item0x24.setItemTitleRid(R.string.Ambientlightcontrol);
            item0x24.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        lightList = InitAndaddtoList(lightList, item0x24);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x29 == null) {
            item0x29 = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830229"}};
            item0x29.setItemDialogObject(object);
            item0x29.setItemTitleRid(R.string.hw_chAn_atmos_light);
            item0x29.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1);
            item0x29.setItemIndexMax(8);
            item0x29.setItemIndexMin(1);
            item0x29.setItemIndexSetup(1);
            item0x29.setUnit(getStr(R.string.level));
            item0x29.setItemIndex(1);
        }
        lightList = InitAndaddtoList(lightList, item0x29);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item0x2A == null) {
            item0x2A = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"83022A"}};
            item0x2A.setItemDialogObject(object);
            item0x2A.setItemTitleRid(R.string.changan_envlight_color);
            item0x2A.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG_plus1);
            item0x2A.setItemIndexMax(32);
            item0x2A.setItemIndexMin(1);
            item0x2A.setItemIndexSetup(1);
            item0x2A.setUnit(" ");
            item0x2A.setItemIndex(1);
        }
        lightList = InitAndaddtoList(lightList, item0x2A);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);
    }

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key) {
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("EF037D0101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("EF037D0100");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("EF047D02100B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("EF047D021001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D02000B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D020001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D02020B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D020201");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D02010B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D020101");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D02030B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D020301");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("EF037D4001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("EF037D4000");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("EF037D4101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("EF037D4100");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("EF037D4480");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("EF037D4481");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("EF047D450080");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("EF047D450081");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("EF047D450180");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("EF047D450181");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("EF037D4200");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("EF037D4201");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("EF037D4701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("EF037D4700");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("EF037D4801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("EF037D4800");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("EF037D4301");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("EF037D4302");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("EF037D4303");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("EF037D4304");
                break;
            //PTC
            //空气清新系统
        }
    }

    //空调悬浮球，隐藏显示空调设置界面
    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
        }
    }
    private void readNewEnergy(byte[] pData, int size) {
        mCanbusData.orderTimeFromHour = Util.getData(pData[2], 0, 3) * 4 + Util.getData(pData[3], 6, 7);
        mCanbusData.orderTimeFromMin = Util.getData(pData[3], 0, 5);
        mCanbusData.orderTimeToHour = Util.getData(pData[4], 0, 3) * 4 + Util.getData(pData[5], 6, 7);
        mCanbusData.orderTimeToMin = Util.getData(pData[5], 0, 5);
        //
//		mCanbusData.isCycle=Util.getData(pData[6],0);
//		mCanbusData.hasMonday=Util.getData(pData[6],1);
//		mCanbusData.hasTuesday=Util.getData(pData[6],2);
//		mCanbusData.hasWendsday=Util.getData(pData[6],3);
//		mCanbusData.hasThursday=Util.getData(pData[6],4);
//		mCanbusData.hasFriday=Util.getData(pData[6],5);
//		mCanbusData.hasSaturday=Util.getData(pData[6],6);
//		mCanbusData.hasSunday=Util.getData(pData[6],7);
        //
        mCanbusData.startDay = Util.getData(pData[7], 0, 2);
        mCanbusData.startHour = Util.getData(pData[7], 3, 7);
        mCanbusData.startMin = Util.getData(pData[8], 2, 7);
        //
        mCanbusData.electricRank = pData[9] & 0xFF;
        mCanbusData.powerStream = pData[10] & 0xFF;
        if (mCanbusData.electricRank > 10) {
            mCanbusData.electricRank = 10;
        }
        if (mCanbusData.powerStream > 10) {
            mCanbusData.powerStream = 10;
        }
        //
        mCanbusData.i_pedal = Util.getData(pData[11], 7);
        mCanbusData.ultimate_energy_saving=Util.getData(pData[12], 7);
        mCanbusData.long_distance_winter=Util.getData(pData[12], 6);
        mCanbusData.eco=Util.getData(pData[12], 4);
        mCanbusData.creep=Util.getData(pData[12], 5);
        mCanbusData.powerPercent=pData[13];
        mCanbusData.charging_limit=pData[14];
        mCanbusData.discharge_threshold=pData[15];
        mCanbusData.estimated_range=pData[16];
        mCanbusData.energyRank = Util.getData(pData[11], 0, 1);
        if (mCanbusData.energyRank == 3) {
            mCanbusData.energyRank = 0;
        }

        mCanbusData.energyDriveMode = Util.getData(pData[11], 6);
        if (mCanbusData.energyDriveMode == 2) {
            mCanbusData.energyDriveMode = 0;
        }

        mCanbusData.energyBattery = Util.getData(pData[11], 2,5);

        //
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanbusData, 0);
    }
}
