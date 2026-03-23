package com.hcn.autocan.raise.Dongfeng;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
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
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.K_BACKLIGHT;

/**
 * @author lhr
 * 2018-09-30
 * 文档：睿志诚_东风风神_串口通信协议
 */
public class Decoder_Raise_AX7 extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "raise AX7 -->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;

    private CanData_Raise_AX7 mCanbusData;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_max_front,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
    };

    int[][] Menu_19AX7 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_panorama, R.string.panoram},
            { R.drawable.can_air, R.string.main_carAir },
            {R.drawable.can_info, R.string.main_carinfo },
    };

    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360) {
            return menu_set_360;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_YX
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_YX
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
            return Menu_19AX7;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20
            || AutoCanBusType.eCBT_RAISE_DF_X37 == CanApp.getCanBusType()
                ) {
            return menu_set_air_info;
        }else if(AutoCanBusType.eCBT_RAISE_DF_D27 == CanApp.getCanBusType()) {
            return menu_set_info;
        }else if(AutoCanBusType.eCBT_RAISE_DF_19_20_EX1 == CanApp.getCanBusType()) {
            return menu_info;
        }


        return null;
    }

    public Decoder_Raise_AX7(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_AX7();
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360
               ) {
            initSetting();
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_20_YX
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_X37
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_D27
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_YX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_20_EX1
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual
        ){
            initSetting_0x29();
            initInfoItem();
        }
        mRadarOnClick = new ChangAnRadarOnClick();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360 ||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_20_YX
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_YX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
        }
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360) {
                            layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.GONE);
                            layout_360_ctrl = null;
                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            camera_close = null;
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);

                            mHandler.removeMessages(DISMISS_ICON);
                            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        }else if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual){
                            layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl=null;
                            ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE );
                            imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);

                            Button btn_temp;
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                            btn_temp.setText(R.string.front_camera);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                            btn_temp.setText(R.string.rear_camera);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                            btn_temp.setText(R.string.left_camera);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                            btn_temp.setText(R.string.right_camera);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn_temp.setText(R.string.enter_fullscreen);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn_temp.setText(R.string.exit_fullscreen);

                            mHandler.removeMessages(DISMISS_ICON);
                            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        }else if(AutoCanBusType.eCBT_RAISE_DF_20_YX==CanApp.getCanBusType()||
                                AutoCanBusType.eCBT_RAISE_DF_21_YX==CanApp.getCanBusType()){
                            layout_360_YX=(ScrollView)mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                            layout_360_YX.setVisibility(View.VISIBLE);
                            layout_360_YX=null;
                            ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE );
                            imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);

                            Button btn_temp;
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button1);
                            btn_temp.setVisibility(View.VISIBLE);
                            if(mCanbusData.getStatus_360_mode()==0) {
                                btn_temp.setText(R.string.landwind_2d);
                            }else {
                                btn_temp.setText(R.string.landwind_3d);
                            }

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button2);
                            btn_temp.setVisibility(View.VISIBLE);
                            if(mCanbusData.getStatus_full_screen()==0){
                            btn_temp.setText(R.string.enter_fullscreen);
                            }else {
                                btn_temp.setText(R.string.exit_fullscreen);
                            }

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button3);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_baic_front);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button4);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_baic_rear);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button5);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_baic_left);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button6);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_baic_right);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button7);
                            if(mCanbusData.getStatus_360_mode()==1) {
                                btn_temp.setVisibility(View.VISIBLE);
                            }else{
                                btn_temp.setVisibility(View.GONE);
                            }
                            btn_temp.setText(R.string.str_baic_front_left);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button8);
                            if(mCanbusData.getStatus_360_mode()==1) {
                                btn_temp.setVisibility(View.VISIBLE);
                            }else{
                                btn_temp.setVisibility(View.GONE);
                            }
                            btn_temp.setText(R.string.str_baic_front_right);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button9);
                            if(mCanbusData.getStatus_360_mode()==1) {
                                btn_temp.setVisibility(View.VISIBLE);
                            }else{
                                btn_temp.setVisibility(View.GONE);
                            }
                            btn_temp.setText(R.string.str_baic_rear_left);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button10);
                            if(mCanbusData.getStatus_360_mode()==1) {
                                btn_temp.setVisibility(View.VISIBLE);
                            }else{
                                btn_temp.setVisibility(View.GONE);
                            }
                            btn_temp.setText(R.string.str_baic_rear_right);

                            mHandler.removeMessages(DISMISS_ICON);
                            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        }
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
    public void RequestData() {
        sendStringCmd("90027F");
        sendStringCmd("900228");
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360) {
            sendStringCmd("900227");
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_AX7();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x23:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (!Util.checkDiff(pData, pannelArr, pData[1], 2)) {
                    return false;
                }
                pannelArr = pData;
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else if ((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x36:
                ReadOutDoorTemp(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x41:
            case 0x40:
                ReadEnergyInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x24:
                ReadRadarInfo(pData, size);
                break;
            case 0x25:
                ReadRadarInfo(pData, size);
                break;
            case 0x26:
                ReadRadarInfo(pData, size);
                break;
            case 0x28:
                ReadDoorInfo(pData, size);
                break;
            case 0x30:
                //为了做到兼容，不管带不带360 都显示动态轨迹。客户可以手动隐藏 动态轨迹
                readAngleInfoM6(pData[3], pData[2]);
                break;
            case (byte) 0x7F:
                ReadVersionInfo(pData, size);
                break;
            case 0x27:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360) {
                    ReadSettingInfo(pData, size);
                }
                break;
            case 0x29:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_YX
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_D27
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_X37
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_YX
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
                    ReadSettingInfo(pData, size);
                }
                break;
            case 0x7D:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
                    hasDoor = true;
                    hasAngle = false;
                    readCarInfo_7D(pData, size);
                }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_YX
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_YX){
                    hasDoor = true;
                    hasAngle = true;
                    readCarInfo_7D(pData, size);
                }
                break;
            case 0x7E:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
                    readFuction(pData, size);
                }
                break;
        }
        return false;
    }

    private void ReadEnergyInfo(byte[] pData, int size) {
        if(myCarInfoList ==null) 	{
            myCarInfoList =new ArrayList<ICarInfoItem>();
        }
        if(pData[0] == 0x40){
            info_0x4000.setValue((Util.get1byteToShort(pData[2])-80)+" kw");
            info_0x4001.setValue(Util.get1byteToShort(pData[3])+" kw");
            info_0x4002.setValue(Util.get2byteToInt(pData[4],pData[5]) *0.1 +" kwh/100km");
            info_0x4004.setValue(Util.get2byteToInt(pData[6],pData[7]) +" km");
            info_0x4006.setValue(Util.get1byteToShort(pData[8])+"%");
            info_0x4007.setValue(Util.get1byteToShort(pData[9])+"%");
            info_0x4008.setValue(Util.get2byteToInt(pData[10],pData[11]) *0.1 +" km");

            checkout(1, info_0x4000);
            checkout(1, info_0x4001);
            checkout(1, info_0x4002);
            checkout(1, info_0x4004);
            checkout(1, info_0x4006);
            checkout(1, info_0x4007);
            checkout(1, info_0x4008);

        }else if(pData[0] == 0x41){

            info_0x4100.setValue(Util.get1byteToShort(pData[2])+"");
            String time = (2000+Util.get1byteToShort(pData[3]))+"."+Util.get1byteToShort(pData[4])+"." +
                    +Util.get1byteToShort(pData[5])+"_"+Util.get1byteToShort(pData[6])+"."
                    +Util.get1byteToShort(pData[7]);
            info_0x4101.setValue(time);
            info_0x4106.setValue(Util.get1byteToShort(pData[8])+"");
            info_0x4107.setValue(Util.get2byteToInt(pData[9],pData[10]) * 0.1 +"km");
            info_0x4109.setValue(Util.get2byteToInt(pData[11],pData[12]) * 0.1 +"kWh/100km");

            checkout(1, info_0x4100);
            checkout(1, info_0x4101);
            checkout(1, info_0x4106);
            checkout(1, info_0x4107);
            checkout(1, info_0x4109);
        }
    }

    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;
    int pm_value = -1;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.windMode(dealWindMode(pData[3]));
        if (pData[3] == 0x05 || pData[3] == 0x04){
            air_obj.frontDisFog(1);
        }else {
            air_obj.frontDisFog(0);
        }
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]);
        air_obj.setLeftTemp(getTemp(pData[5]));
        air_obj.setRightTemp(getTemp(pData[5]));
        pm_value = pData[6] & 0xFF;

        if (pm_value > 0) {
            mCanbusData.CanVersion = version + "  pm2.5:" + pm_value + "";
            mCanbusData.setRefreshType(CanBaseData.CanVersionType);
            NotifyUI(mCanbusData, pData[1]);
        }

        if (Util.isPort()) {
            mAirView.Refresh();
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

    private String getTemp(int data) {
        String string = "";
        int result = data & 0xff;
        if (result >= 0x40) {
            if (result == 0x40) {
                string = "LO";
            } else if (result == 0x60) {
                string = "HI";
            } else {
                float ltemp = 0;
                if (result > 0x40 && result < 0x60) {
                    ltemp = 16 + (result - 0x40) * step;
                }
                if (ltemp == 0)
                    string = String.format("--", ltemp);
                else
                    string = String.format("%.1f", ltemp);
            }
        } else {
            if (result == 0x00) {
                string = "LO";
            } else if (result == 0x10) {
                string = "HI";
            } else {
                float ltemp = 0;
                if (result > 0x00 && result < 0x10) {
                    ltemp = 16 + result;
                }
                if (ltemp == 0)
                    string = String.format("--", ltemp);
                else
                    string = String.format("%.1f", ltemp);
            }
        }
        return string;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x04:
                return MyContants.WM_UP_DOWN;
            case 0x05:
                return MyContants.WM_UP;
        }
        return 0;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadOutDoorTemp(byte[] pData, int size) {
        // TODO Auto-generated method stub
        String outDoorTemp = "";
        if (Util.getData(pData[2], 7, 7) == 1) {
            outDoorTemp = "-";
        } else {
            outDoorTemp = "";
        }

        int outdoorTemp = Util.getData(pData[2], 0, 6);
        mCanbusData.outdoortemp = outDoorTemp + String.format("%d", outdoorTemp)
                + mServiceContext.getString(R.string.Centigrade);
//	       	 mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//			  NotifyUI(mCanbusData, pData[1]); 

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        if (pData[0] == 0x27) {
            item_df_turn.setItemIndex(Util.getData(pData[2], 1, 1));
            item_df_blind.setItemIndex(Util.getData(pData[2], 0, 0));
            mCanbusData.setStatus_blind(Util.getData(pData[2], 0, 0));
            mCanbusData.setStatus_turn(Util.getData(pData[2], 1, 1));
            initSetting();
        } else if (pData[0] == 0x29) {
            item_Welcome.setItemIndex(Util.getData(pData[2], 6, 7));
            item_auto_trip_lock.setItemIndex(Util.getData(pData[2], 5));
            item_AutoParkingSystem.setItemIndex(Util.getData(pData[2], 4));
            item_front_crash_warn.setItemIndex(Util.getData(pData[2], 3));
            item_steep_slow_start.setItemIndex(Util.getData(pData[2], 2));
            item_blind.setItemIndex(Util.getData(pData[2], 1));
            item_auto_close_window.setItemIndex(Util.getData(pData[2], 0));
            item_leave_auto_lock.setItemIndex(Util.getData(pData[3], 7));
            item_pm25_clear.setItemIndex(Util.getData(pData[3], 6));
            item_side_view_image.setItemIndex(Util.getData(pData[3], 5));
            item_voice_control_skylight.setItemIndex(Util.getData(pData[3], 4));
            item_CarLanguage.setItemIndex(Util.getData(pData[3], 3));

            item_fast_lower_tempreture.setItemIndex(Util.getData(pData[4], 7));
            itemOneClickWarm.setItemIndex(Util.getData(pData[4], 6));
            itemSmogMode.setItemIndex(Util.getData(pData[4], 5));
            itemParkMode.setItemIndex(Util.getData(pData[4], 4));
            itemBabysit.setItemIndex(Util.getData(pData[4], 3));
            itemSmokeMode.setItemIndex(Util.getData(pData[4], 2));
            itemRainSnow.setItemIndex(Util.getData(pData[4], 1));

            if (Util.getData(pData[5], 4, 7) != 0) {
                itemPersonalPanelLeft.setItemIndex(Util.getData(pData[5], 4, 7) - 1);
            }
            if (Util.getData(pData[5], 0, 3) != 0) {
                itemPersonalPanelRight.setItemIndex(Util.getData(pData[5], 0, 3) - 1);
            }

            itemPanelBrightness.setItemIndex(Util.getData(pData[6], 5, 7) - 1);
            itemAtmosLamp.setItemIndex(Util.getData(pData[6], 4));
            itemAtmosColor.setItemIndex(Util.getData(pData[6], 0, 3) - 1);
            itemAtmosBrightness.setItemIndex(Util.getData(pData[7], 4, 7) - 1);

            itemEletricSwitch.setItemIndex(Util.getData(pData[8], 7));
            itemEletricAutoLock.setItemIndex(Util.getData(pData[8], 6));
            itemEletricFoot.setItemIndex(Util.getData(pData[8], 5));
            itemEletricDelay.setItemIndex(Util.getData(pData[8], 2, 4) - 1);
            item_0x24.setItemIndex(Util.getData(pData[8], 1));
            //20奕炫才支持 以下设置项
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_YX ||
                    CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_YX) {
                if (Util.getData(pData[9], 6, 7) >= 0 && Util.getData(pData[9], 6, 7) <= 2) {
                    item_0x1F.setItemIndex(Util.getData(pData[9], 6, 7));
                }
                item_0x20.setItemIndex(Util.getData(pData[9], 5, 5));
                if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_YX) {
                    item_0x21.setItemIndex(Util.getData(pData[9], 4, 4));
                    item_0x22.setItemIndex(Util.getData(pData[9], 3, 3));
                }
            }
            if(size >= 11) {
                item_0x23.setItemIndex(Util.getData(pData[10], 5, 7));
                item_0x25.setItemIndex(Util.getData(pData[10], 2, 4) - 1);
                item_0x26.setItemIndex(Util.getData(pData[10], 0, 1) - 1);
            }
            if (size >= 12){
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_YX) {
                    item_0x27.setItemIndex(Util.getData(pData[11], 7, 7));
                    item_0x28.setItemIndex(Util.getData(pData[11], 6, 6));
                    item_0x29.setItemIndex(Util.getData(pData[11], 5, 5));
                    item_0x2A.setItemIndex(Util.getData(pData[11], 4, 4));
                }
            }
        }


        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void panelClick(int keyCode) {
        // TODO Auto-generated method stu
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keyCode) {
            case 0x01:
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18) {
                    PerformSWCKey(mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER);
                    mCurrentSWCKeyCode = 0;
                } else {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }
                break;
            case 0x0A:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual
                        ) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_A60) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x20:
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;

            case 0x23://下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x32:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x35:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x36:
            case 0x37:
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x39:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            default:
                break;
        }
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        // mDoorView.mFront=Util.getData(pData[2],2,2);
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
            if (old_door_data != Util.getData(pData[2], 3, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 3, 7);

        if(myCarInfoList ==null) 	{
            myCarInfoList =new ArrayList<ICarInfoItem>();
        }

        info_available_oil.setTitle(getStr(R.string.hw_chAn_re_oil));
        if ((pData[3]&0xFF) == 0xFF){
            info_available_oil.setValue("--");
        }else {
            info_available_oil.setValue((pData[3]&0xFF) +"%");
        }
        if(!myCarInfoList.contains(info_available_oil)) {
            myCarInfoList.add(info_available_oil);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        //方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[0] == 0x24) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[3], 5);
            mRadarVedioView.mRearRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[3], 5);
            mFrontRadarView.mRearRight = getRadarLevel(pData[4], 4);
        } else if (pData[0] == 0x25) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);
        } else if (pData[0] == 0x26) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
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

    String version = "";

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
        version = "";
        try {
            version = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }
        Log.i(TAG, "lhr version " + version);
        if (pm_value > 0) {
            mCanbusData.CanVersion = version + "  pm2.5:" + pm_value + "";
        } else {
            mCanbusData.CanVersion = version;
        }
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0B://上一曲，菜单左
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }
                break;
            case 0x0C://下一曲，菜单右
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    public String getStr(int str_id) {
        return mServiceContext.getResources().getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param dataH
     */

    private void readAngleInfoM6(byte dataH, byte dataL) {
        int eps = 0;
        int direction = 0;
        eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));
//		 eps=dataH<<8+dataL;
//		 if(eps<0)
//		 {
//			 	direction = 1;
//	    		eps=-eps/100;
//		 }else {
//			 direction = -1;
//	    		eps=eps/100;
//		 }
        if (Util.getData(dataH, 7, 7) == 1) {
            direction = -1;
            eps = (65535 - eps);
            eps = eps / 100;
        } else {
            direction = 1;
            eps = eps / 100;
        }

        Log.i(TAG, "esp " + eps);
        Log.i(TAG, "direction " + direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub

    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_X37
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_20_EX1) {
            sendTimeInfo();
        }
        Time t = new Time();
        if (t.second % 3 == 0x00) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18_360) {
                sendStringCmd("850102");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_18) {
                sendStringCmd("850101");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7) {
                sendStringCmd("850100");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19AX3) {
                sendStringCmd("850103");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_19_360) {
                sendStringCmd("850104");
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_AX7_20) {
                sendStringCmd("850100");
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid) {
                sendStringCmd("850108");
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual) {
                sendStringCmd("850109");
            }
        }
    }


    Time time = null;
    Calendar calendar = Calendar.getInstance();
    private void sendTimeInfo() {
        Time time = new Time();
        time.setToNow();
        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        calendar = Calendar.getInstance();
        srcCmd[0] = (byte) 0xA6;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[4] = (byte) calendar.get(Calendar.DATE);
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    ISettingItem item_df_turn = new SettingItem();
    ISettingItem item_df_blind = new SettingItem();
    //伴我回家
    ISettingItem item_Welcome = new SettingItem();
    //行车自动落锁
    ISettingItem item_auto_trip_lock = new SettingItem();
    //自动紧急制动
    ISettingItem item_AutoParkingSystem = new SettingItem();
    //前向碰撞预警
    ISettingItem item_front_crash_warn = new SettingItem();
    //陡坡缓降启动
    ISettingItem item_steep_slow_start = new SettingItem();
    //盲点监测
    ISettingItem item_blind = new SettingItem();
    //下雨自动关窗
    ISettingItem item_auto_close_window= new SettingItem();
    //离车后自动落锁
    ISettingItem item_leave_auto_lock= new SettingItem();
    //PM 2.5 净化功能
    ISettingItem item_pm25_clear= new SettingItem();
    //侧视影像辅助
    ISettingItem item_side_view_image= new SettingItem();
    //语音控制天窗
    ISettingItem item_voice_control_skylight= new SettingItem();
    //语言
    ISettingItem item_CarLanguage= new SettingItem();

    ArrayList<ISettingItem> settingList = null;
    IMenuItem menuSetting;
    IMenuItem sceneModeSetting = null;
    ArrayList<ISettingItem> sceneModeList = null;
    IMenuItem personalPanelSetting = null;
    ArrayList<ISettingItem> personalPanelSettingList = null;
    IMenuItem panelBrightnessEnvlightSetting = null;
    ArrayList<ISettingItem> panelBrightnessEnvlightList = null;
    IMenuItem eletricRearDoorSetting = null;
    ArrayList<ISettingItem> eletricRearDoorList = null;

    String df_turn[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    String df_blind[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    String st_welcome[][] =
            {{getStr(R.string.raise_HomeLight_15s), getStr(R.string.raise_HomeLight_30s), getStr(R.string.jac_fortyfive_second), getStr(R.string.raise_HomeLight_60s)}
            ,{"89020100", "89020101","89020102", "89020103"}};

    String st_auto_trip_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020200", "89020201"}};
    String st_AutoParkingSystem[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020300", "89020301"}};
    String st_front_crash_warn[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020400", "89020401"}};
    String st_steep_slow_start [][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020500", "89020501"}};
    String st_blind[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020600", "89020601"}};
    String st_auto_close_window[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020700", "89020701"}};
    String st_leave_auto_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020800", "89020801"}};
    String st_pm25_clear[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020900", "89020901"}};
    String st_side_view_image[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020B00", "89020B01"}};
    String st_voice_control_skylight[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89020A00", "89020A01"}};
    String st_CarLanguage[][] =
            {{getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN)}
                    , {"89020D00", "89020D01"}};

    //情景模式
    //快速降温模式
    ISettingItem item_fast_lower_tempreture= new SettingItem();

    ISettingItem itemOneClickWarm = new SettingItem();
    String strOneClickWarm[][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021100", "89021101"}
    };
    ISettingItem itemSmogMode = new SettingItem();
    String strSmogMode[][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021200", "89021201"}
    };
    ISettingItem itemParkMode = new SettingItem();
    String strParkMode[][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021300", "89021301"}
    };
    ISettingItem itemBabysit = new SettingItem();
    String strBabysit [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021400", "89021401"}
    };
    ISettingItem itemSmokeMode = new SettingItem();
    String strSmokeMode [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021500", "89021501"}
    };
    ISettingItem itemRainSnow = new SettingItem();
    String strRainSnow [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021600", "89021601"}
    };

    String st_fast_lower_tempreture[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"89021000", "89021001"}};

    ISettingItem itemPersonalPanelLeft = new SettingItem();
    String strPersonalPanelLeft[][]={
            {getStr(R.string.ODB_Enginespeed), getStr(R.string.str_key_navi), getStr(R.string.outside_tempreture)},
            {"89020E00", "89020E01","89020E02"}
    };

    ISettingItem itemPersonalPanelRight = new SettingItem();
    String strPersonalPanelRight[][]={
            {getStr(R.string.ODB_Enginespeed), getStr(R.string.str_key_navi), getStr(R.string.outside_tempreture)},
            {"89020F00", "89020F01","89020F02"}
    };

    ISettingItem itemPanelBrightness = new SettingItem();
    String strPanelBrightness [][]={
            {"1", "2", "3", "4", "5", "6"},
            {"89021701", "89021702", "89021703",
                    "89021704", "89021705", "89021706"}
    };

    ISettingItem itemAtmosLamp = new SettingItem();
    String strAtmosLamp [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021800", "89021801"}
    };

    ISettingItem itemAtmosColor = new SettingItem();
    String strAtmosColor [][]={
            {getStr(R.string.red),getStr(R.string.pink),getStr(R.string.golden),getStr(R.string.orange),
                    getStr(R.string.blue),getStr(R.string.golf_white),getStr(R.string.green)},
            {"89021901", "89021902", "89021903", "89021904",
                    "89021905", "89021906", "89021907"}
    };

    ISettingItem itemAtmosBrightness = new SettingItem();
    String strAtmosBrightness [][]={
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"},
            {"89021A01", "89021A02", "89021A03",
                    "89021A04", "89021A05", "89021A06",
                    "89021A07", "89021A08", "89021A09",
                    "89021A0A",}
    };

    ISettingItem itemEletricSwitch = new SettingItem();
    String strElectricSwitch [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021B00", "89021B01"}
    };

    ISettingItem itemEletricAutoLock = new SettingItem();
    String strElectricAutoLock [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021C00", "89021C01"}
    };

    ISettingItem itemEletricFoot = new SettingItem();
    String strElectricFoot [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89021D00", "89021D01"}
    };

    ISettingItem itemEletricDelay = new SettingItem();
    String strElectricDelay [][]={
            {"10s", "15s", "20s", "30s"},
            {"89021E01", "89021E02", "89021E03", "89021E04"}
    };
    //前碰撞预警
    ISettingItem item_0x1F = new SettingItem();
    String str_0x1F [][]={
            {getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
            {"89021F00", "89021F01", "89021F02"}
    };
    //后视镜自动折叠
    ISettingItem item_0x20 = new SettingItem();
    String str_0x20 [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89022000", "89022001"}
    };
    //360 影像辅助线
    ISettingItem item_0x21 = new SettingItem();
    String str_0x21 [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89022100", "89022101"}
    };
    //迎宾灯
    ISettingItem item_0x22 = new SettingItem();
    String str_0x22 [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89022200", "89022201"}
    };
    //主题变更
    ISettingItem item_0x23 = new SettingItem();
    String str_0x23 [][]={
            {getStr(R.string.technology_blue),getStr(R.string.str_charm_gold), getStr(R.string.str_charm_orange)},
            {"89022301", "89022302", "89022303"}
    };
    //背门关闭自动落锁功能使能开关
    ISettingItem item_0x24 = new SettingItem();
    String str_0x24 [][]={
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
            {"89022400", "89022401"}
    };
    //语言
    ISettingItem item_0x25 = new SettingItem();
    String str_0x25 [][]={
            {getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN),
            getStr(R.string.str_russian), getStr(R.string.str_arabic)},
            {"89022501", "89022502","89022503", "89022504"}
    };
    //组合仪表风格设置
    ISettingItem item_0x26 = new SettingItem();
    String str_0x26 [][]={
            {getStr(R.string.str_record), getStr(R.string.str_zijin)},
            {"89022601", "89022602"}
    };

    //车道保持辅助系统
    ISettingItem item_0x27 = new SettingItem();
    String str_0x27[][]={
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"89022700", "89022701"}
    };

    //车道保持方式
    ISettingItem item_0x28 = new SettingItem();
    String str_0x28[][]={
            {getStr(R.string.lane_depatrue_warning), getStr(R.string.str_lane_keeping_assist)},
            {"89022800", "89022801"}
    };

    //车道保持方式
    ISettingItem item_0x29 = new SettingItem();
    String str_0x29[][]={
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"89022900", "89022901"}
    };

    //驾驶模式记忆
    ISettingItem item_0x2A = new SettingItem();
    String str_0x2A[][] = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"89022A00", "89022A01"}
    };

    private void initSetting() {
        if (settingList == null){
            settingList = new ArrayList<ISettingItem>();
            menuSetting = new MenuItem();
        }
        item_df_turn.setItemTitle(getStr(R.string.raise_df_turn));
        item_df_turn.setItemDialogStr(df_turn);
        item_df_turn.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        item_df_blind.setItemTitle(getStr(R.string.raise_df_blind));
        item_df_blind.setItemDialogStr(df_blind);
        item_df_blind.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_df_turn);
        settingList = addToSettingItem(settingList, item_df_blind);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    private void initSetting_0x29() {
        if (settingList == null) {
            settingList = new ArrayList<ISettingItem>();
            menuSetting = new MenuItem();
            menuSetting.setMenuTitle(getStr(R.string.original_vehicle_setting));
            menuSetting.setSettingItem(settingList);
        }
        item_Welcome.setItemTitle(getStr(R.string.Welcome));
        item_Welcome.setItemDialogStr(st_welcome);

        item_auto_trip_lock.setItemTitle(getStr(R.string.auto_trip_lock));
        item_auto_trip_lock.setItemDialogStr(st_auto_trip_lock);

        item_AutoParkingSystem.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
        item_AutoParkingSystem.setItemDialogStr(st_AutoParkingSystem);

        item_front_crash_warn.setItemTitle(getStr(R.string.front_crash_warn));
        item_front_crash_warn.setItemDialogStr(st_front_crash_warn);

        item_steep_slow_start.setItemTitle(getStr(R.string.steep_slow_start));
        item_steep_slow_start.setItemDialogStr(st_steep_slow_start);

        item_blind.setItemTitle(getStr(R.string.raise_kia_blind));
        item_blind.setItemDialogStr(st_blind);

        item_auto_close_window.setItemTitle(getStr(R.string.rain_auto_close_window));
        item_auto_close_window.setItemDialogStr(st_auto_close_window);

        item_leave_auto_lock.setItemTitle(getStr(R.string.leave_auto_lock));
        item_leave_auto_lock.setItemDialogStr(st_leave_auto_lock);

        item_pm25_clear.setItemTitle(getStr(R.string.pm25_clear));
        item_pm25_clear.setItemDialogStr(st_pm25_clear);

        item_side_view_image.setItemTitle(getStr(R.string.side_view_image));
        item_side_view_image.setItemDialogStr(st_side_view_image);

        item_voice_control_skylight.setItemTitle(getStr(R.string.voice_control_skylight));
        item_voice_control_skylight.setItemDialogStr(st_voice_control_skylight);

        item_CarLanguage.setItemTitle(getStr(R.string.CarLanguage));
        item_CarLanguage.setItemDialogStr(st_CarLanguage);

        item_0x1F.setItemTitle(getStr(R.string.front_collision_early_warning_sensitivity));
        item_0x1F.setItemDialogStr(str_0x1F);

        item_0x20.setItemTitle(getStr(R.string.side_rearview_mirror_auto_fold));
        item_0x20.setItemDialogStr(str_0x20);

        item_0x21.setItemTitle(getStr(R.string.str_360_assist_line));
        item_0x21.setItemDialogStr(str_0x21);

        item_0x22.setItemTitle(getStr(R.string.greeting_light));
        item_0x22.setItemDialogStr(str_0x22);

        item_0x23.setItemTitle(getStr(R.string.theme_set));
        item_0x23.setItemDialogStr(str_0x23);

        item_0x24.setItemTitle(getStr(R.string.str_automatic_lock));
        item_0x24.setItemDialogStr(str_0x24);

        item_0x25.setItemTitle(getStr(R.string.HDF1_Language));
        item_0x25.setItemDialogStr(str_0x25);

        item_0x26.setItemTitle(getStr(R.string.str_instrument_style));
        item_0x26.setItemDialogStr(str_0x26);

        item_0x27.setItemTitle(getStr(R.string.lane_keeping_assist_system));
        item_0x27.setItemDialogStr(str_0x27);

        item_0x28.setItemTitle(getStr(R.string.lane_keeping_mode));
        item_0x28.setItemDialogStr(str_0x28);

        item_0x29.setItemTitle(getStr(R.string.traffic_sign_recognition));
        item_0x29.setItemDialogStr(str_0x29);

        item_0x2A.setItemTitle(getStr(R.string.drive_mode_memory));
        item_0x2A.setItemDialogStr(str_0x2A);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_Welcome);
        settingList = addToSettingItem(settingList, item_auto_trip_lock);
        settingList = addToSettingItem(settingList, item_AutoParkingSystem);
        settingList = addToSettingItem(settingList, item_front_crash_warn);
        settingList = addToSettingItem(settingList, item_steep_slow_start);
        settingList = addToSettingItem(settingList, item_blind);
        settingList = addToSettingItem(settingList, item_auto_close_window);
        settingList = addToSettingItem(settingList, item_leave_auto_lock);
        settingList = addToSettingItem(settingList, item_pm25_clear);
        settingList = addToSettingItem(settingList, item_side_view_image);
        settingList = addToSettingItem(settingList, item_voice_control_skylight);
        if(AutoCanBusType.eCBT_RAISE_DF_X37 == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, item_0x25);
        }else {
            settingList = addToSettingItem(settingList, item_CarLanguage);
        }
        if(AutoCanBusType.eCBT_RAISE_DF_20_YX == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, item_0x1F);
            settingList = addToSettingItem(settingList, item_0x20);
            settingList = addToSettingItem(settingList, item_0x21);
            settingList = addToSettingItem(settingList, item_0x22);
        }

        if(AutoCanBusType.eCBT_RAISE_DF_21_YX == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, item_0x1F);
            settingList = addToSettingItem(settingList, item_0x20);
            settingList = addToSettingItem(settingList, item_0x27);
            settingList = addToSettingItem(settingList, item_0x28);
            settingList = addToSettingItem(settingList, item_0x29);
            settingList = addToSettingItem(settingList, item_0x2A);
        }

        if (sceneModeList == null) {
            sceneModeList = new ArrayList<ISettingItem>();
            sceneModeSetting = new MenuItem();
            sceneModeSetting.setMenuTitle(getStr(R.string.scene_mode));
            sceneModeSetting.setSettingItem(sceneModeList);
        }
        item_fast_lower_tempreture.setItemTitle(getStr(R.string.fast_lower_tempreture));
        item_fast_lower_tempreture.setItemDialogStr(st_fast_lower_tempreture);
        item_fast_lower_tempreture.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        itemOneClickWarm.setItemTitle(getStr(R.string.one_click_warm));
        itemOneClickWarm.setItemDialogStr(strOneClickWarm);
        itemSmogMode.setItemTitle(getStr(R.string.smog_mode));
        itemSmogMode.setItemDialogStr(strSmogMode);
        itemParkMode.setItemTitle(getStr(R.string.park_mode));
        itemParkMode.setItemDialogStr(strParkMode);
        itemBabysit.setItemTitle(getStr(R.string.care_baby));
        itemBabysit.setItemDialogStr(strBabysit);
        itemSmokeMode.setItemTitle(getStr(R.string.smoke_mode));
        itemSmokeMode.setItemDialogStr(strSmokeMode);
        itemRainSnow.setItemTitle(getStr(R.string.rain_snow_mode));
        itemRainSnow.setItemDialogStr(strRainSnow);

        sceneModeList.clear();
        sceneModeList = addToSettingItem(sceneModeList, item_fast_lower_tempreture);
        sceneModeList=addToSettingItem(sceneModeList, itemOneClickWarm);
        sceneModeList=addToSettingItem(sceneModeList, itemSmogMode);
        sceneModeList=addToSettingItem(sceneModeList, itemParkMode);
        sceneModeList=addToSettingItem(sceneModeList, itemBabysit);
        sceneModeList=addToSettingItem(sceneModeList, itemSmokeMode);
        sceneModeList=addToSettingItem(sceneModeList, itemRainSnow);

        if (personalPanelSettingList == null) {
            personalPanelSettingList = new ArrayList<ISettingItem>();
            personalPanelSetting = new MenuItem();
            personalPanelSetting.setMenuTitle(getStr(R.string.personal_panel_setting));
            personalPanelSetting.setSettingItem(personalPanelSettingList);
        }
        itemPersonalPanelLeft.setItemTitle(getStr(R.string.left_instrument_display));
        itemPersonalPanelLeft.setItemDialogStr(strPersonalPanelLeft);
        itemPersonalPanelRight.setItemTitle(getStr(R.string.right_instrument_dispaly));
        itemPersonalPanelRight.setItemDialogStr(strPersonalPanelRight);

        personalPanelSettingList.clear();
        personalPanelSettingList=addToSettingItem(personalPanelSettingList, itemPersonalPanelLeft);
        personalPanelSettingList=addToSettingItem(personalPanelSettingList, itemPersonalPanelRight);

        if (panelBrightnessEnvlightList == null) {
            panelBrightnessEnvlightList = new ArrayList<ISettingItem>();
            panelBrightnessEnvlightSetting = new MenuItem();
            panelBrightnessEnvlightSetting.setMenuTitle(getStr(R.string.panel_brightness_envlight));
            panelBrightnessEnvlightSetting.setSettingItem(panelBrightnessEnvlightList);
        }
        itemPanelBrightness.setItemTitle(getStr(R.string.MGGS_Instrument_brightness));
        itemPanelBrightness.setItemDialogStr(strPanelBrightness);
        itemAtmosLamp.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
        itemAtmosLamp.setItemDialogStr(strAtmosLamp);
        itemAtmosColor.setItemTitle(getStr(R.string.AmbientLightColor));
        itemAtmosColor.setItemDialogStr(strAtmosColor);
        itemAtmosBrightness.setItemTitle(getStr(R.string.bnr_ford_atoms_brightness));
        itemAtmosBrightness.setItemDialogStr(strAtmosBrightness);

        panelBrightnessEnvlightList.clear();
        panelBrightnessEnvlightList=addToSettingItem(panelBrightnessEnvlightList, itemPanelBrightness);
        panelBrightnessEnvlightList=addToSettingItem(panelBrightnessEnvlightList, itemAtmosLamp);
        panelBrightnessEnvlightList=addToSettingItem(panelBrightnessEnvlightList, itemAtmosColor);
        panelBrightnessEnvlightList=addToSettingItem(panelBrightnessEnvlightList, itemAtmosBrightness);
        if(AutoCanBusType.eCBT_RAISE_DF_D27 == CanApp.getCanBusType()) {
            panelBrightnessEnvlightList = addToSettingItem(panelBrightnessEnvlightList, item_0x23);
        }
        if(AutoCanBusType.eCBT_RAISE_DF_X37 == CanApp.getCanBusType()) {
            panelBrightnessEnvlightList = addToSettingItem(panelBrightnessEnvlightList, item_0x26);
        }

        if (eletricRearDoorList == null) {
            eletricRearDoorList = new ArrayList<ISettingItem>();
            eletricRearDoorSetting = new MenuItem();
            eletricRearDoorSetting.setMenuTitle(getStr(R.string.eletric_rear_door));
            eletricRearDoorSetting.setSettingItem(eletricRearDoorList);
        }
        itemEletricSwitch.setItemTitle(getStr(R.string.electric_rear_door_switch));
        itemEletricSwitch.setItemDialogStr(strElectricSwitch);
        itemEletricAutoLock.setItemTitle(getStr(R.string.rear_door_close_auto_lock));
        itemEletricAutoLock.setItemDialogStr(strElectricAutoLock);
        itemEletricFoot.setItemTitle(getStr(R.string.rear_door_kick_sensor));
        itemEletricFoot.setItemDialogStr(strElectricFoot);
        itemEletricDelay.setItemTitle(getStr(R.string.electric_rear_door_delay_close));
        itemEletricDelay.setItemDialogStr(strElectricDelay);

        eletricRearDoorList.clear();
        eletricRearDoorList=addToSettingItem(eletricRearDoorList, itemEletricSwitch);
        eletricRearDoorList=addToSettingItem(eletricRearDoorList, itemEletricAutoLock);
        eletricRearDoorList=addToSettingItem(eletricRearDoorList, itemEletricFoot);
        eletricRearDoorList=addToSettingItem(eletricRearDoorList, itemEletricDelay);
        if(AutoCanBusType.eCBT_RAISE_DF_X37 == CanApp.getCanBusType()) {
            eletricRearDoorList = addToSettingItem(eletricRearDoorList, item_0x24);
        }

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, sceneModeSetting);
        allMenu = addToMenu(allMenu, personalPanelSetting);
        allMenu = addToMenu(allMenu, panelBrightnessEnvlightSetting);
        allMenu = addToMenu(allMenu, eletricRearDoorSetting);
    }

    /**
     * @param iSettingItem
     * @param which
     */
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[3];
        cmdByte[0] = (byte) 0x87;
        cmdByte[1] = 0x01;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_df_turn))) {
            if (which == 0) {
                cmdByte[2] = (byte) (mCanbusData.getStatus_blind());
            } else if (which == 1) {
                cmdByte[2] = (byte) (0x02 | mCanbusData.getStatus_blind());
            }
            sendCmdToCan(cmdByte, cmdByte.length);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_df_blind))) {
            if (which == 0) {
                cmdByte[2] = (byte) (mCanbusData.getStatus_turn() << 1);
            } else if (which == 1) {
                cmdByte[2] = (byte) (mCanbusData.getStatus_turn() << 1 | 0x01);
            }
            sendCmdToCan(cmdByte, cmdByte.length);
        }
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private ScrollView layout_360_YX=null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    sendStringCmd("880102");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("880105");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("880103");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("880104");
                    break;
                case R.id.crtl_360_left_right://进入全屏
                    sendStringCmd("880106");
                    break;
                case R.id.crtl_360_vision_set://退出全屏
                    sendStringCmd("880107");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("880100");
                    break;
                case R.id.backcar_button1:
                    //mode 3D or 2D
                    if(mCanbusData.getStatus_360_mode()==0){
                        mCanbusData.setStatus_360_mode(1);
                    }else {
                        mCanbusData.setStatus_360_mode(0);
                    }
                    sendStringCmd("880108");
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                case R.id.backcar_button2:
                    //full screen ?
                    if(mCanbusData.getStatus_full_screen()==0){
                        sendStringCmd("880106");
                        mCanbusData.setStatus_full_screen(1);
                    }else{
                        sendStringCmd("880107");
                        mCanbusData.setStatus_full_screen(0);
                    }
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                case R.id.backcar_button3:
                    //front
                    if(mCanbusData.getStatus_360_mode()==0){
                        sendStringCmd("880102");
                    }else{
                        sendStringCmd("880111");
                    }
                    break;
                case R.id.backcar_button4:
                    //rear
                    if(mCanbusData.getStatus_360_mode()==0){
                        sendStringCmd("880105");
                    }else{
                        sendStringCmd("880112");
                    }
                    break;
                case R.id.backcar_button5:
                    //left
                    if(mCanbusData.getStatus_360_mode()==0){
                        sendStringCmd("880103");
                    }else{
                        sendStringCmd("880113");
                    }
                    break;
                case R.id.backcar_button6:
                    //right
                    if(mCanbusData.getStatus_360_mode()==0){
                        sendStringCmd("880104");
                    }else{
                        sendStringCmd("880114");
                    }
                    break;
                case R.id.backcar_button7:
                    //front left
                    sendStringCmd("880115");
                    break;
                case R.id.backcar_button8:
                    //front right
                    sendStringCmd("880116");
                    break;
                case R.id.backcar_button9:
                    //rear left
                    sendStringCmd("880117");
                    break;
                case R.id.backcar_button10:
                    //rear right
                    sendStringCmd("880118");
                    break;
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    private static final int UPDATE_UI = 3;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                layout_360_YX=(ScrollView)mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                layout_360_YX.setVisibility(View.GONE);
                layout_360_YX=null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
            case UPDATE_UI:
                Button btn_temp;
                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button1);
                btn_temp.setVisibility(View.VISIBLE);
                if(mCanbusData.getStatus_360_mode()==0) {
                    btn_temp.setText(R.string.landwind_2d);
                }else {
                    btn_temp.setText(R.string.landwind_3d);
                }

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button2);
                btn_temp.setVisibility(View.VISIBLE);
                if(mCanbusData.getStatus_full_screen()==0){
                    btn_temp.setText(R.string.enter_fullscreen);
                }else {
                    btn_temp.setText(R.string.exit_fullscreen);
                }

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button7);
                if(mCanbusData.getStatus_360_mode()==1) {
                    btn_temp.setVisibility(View.VISIBLE);
                }else{
                    btn_temp.setVisibility(View.GONE);
                }
                btn_temp.setText(R.string.str_baic_front_left);

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button8);
                if(mCanbusData.getStatus_360_mode()==1) {
                    btn_temp.setVisibility(View.VISIBLE);
                }else{
                    btn_temp.setVisibility(View.GONE);
                }
                btn_temp.setText(R.string.str_baic_front_right);

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button9);
                if(mCanbusData.getStatus_360_mode()==1) {
                    btn_temp.setVisibility(View.VISIBLE);
                }else{
                    btn_temp.setVisibility(View.GONE);
                }
                btn_temp.setText(R.string.str_baic_rear_left);

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                        R.id.backcar_button10);
                if(mCanbusData.getStatus_360_mode()==1) {
                    btn_temp.setVisibility(View.VISIBLE);
                }else{
                    btn_temp.setVisibility(View.GONE);
                }
                btn_temp.setText(R.string.str_baic_rear_right);
                break;
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_panorama) {
            sendStringCmd("880101");
            handle360Video(true);
        }if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if(imageID == R.drawable.can_info){
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte cmdByte[] = new byte[8];
        cmdByte[0]=(byte) 0xC7;
        cmdByte[1]=(byte) 0x06;
        switch(v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x80;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x20;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x10;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getCycleMode() == 1) {
                        cmdByte[2] = (byte) 0x08;
                    }else{
                        cmdByte[2] = (byte) 0x04;
                    }
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x02;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x04;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x02;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x10;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x08;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x04;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x02;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x02;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x02;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x01;
                }
                break;
        }
        if(event.getAction()!=MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte,cmdByte.length);
        }
        return super.callBackOnTouch(v, event);
    }

    private void readCarInfo_7D(byte[] pData, int size){
        Log.d(TAG,"readCarInfo_7D pData[2]="+pData[2]);
        switch(pData[2]){
            case 0x00:
                readVersionInfo(pData, size);
                break;
            case 0x01:
            case 0x02:
            case 0x03:
            case 0x04:
            case 0x06:
            case 0x07:
            case 0x09:
            case 0x0A:
            case 0x0B:
            case 0x0C:
            case 0x0D:
                readInfoListItem(pData, size);
                break;
            case 0x05:
                readDoorInfo(pData, size);
                break;
            case 0x08:
                readAngleInfo(pData, size);
                break;
            case (byte)0xFF:
                break;
        }
    }

    boolean hasDoor = false;
    boolean hasAngle = false;
    private void readDoorInfo(byte[] pData, int size){
        Log.d(TAG,"readDoorInfo pData[2]="+pData[2]);
        //car door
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
            if (old_door_data != Util.getData(pData[3], 2,7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[3], 0, 4);
    }

    private void readAngleInfo(byte[] pData, int size){
        if(!hasAngle) return;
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
        if(eps > 54)
            eps = 54;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void readVersionInfo(byte[] pData, int size){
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
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, 0);
    }

    private void readFuction(byte[] pData, int size){
        myCarInfoList = null;
        myCarInfoList = new ArrayList<ICarInfoItem>();
        checkout(1, item_pulses_one);
        checkout(1, item_pulses_lf);
        checkout(1, item_pulses_rf);
        checkout(1, item_pulses_lr);
        checkout(1, item_pulses_rr);
        for(int i=0; i<7; i++){
            if(Util.getData(pData[2], i+1) == 1 && item_lightbub.get(i)!=null) {
                if(!myCarInfoList.contains(item_lightbub.get(i))){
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
        if(Util.getData(pData[6], 7) == 1)
            hasDoor = true;
        else
            hasDoor = false;
        checkout(Util.getData(pData[7], 5), item_right_safetybelt);
        checkout(Util.getData(pData[7], 4), item_handpark);
        checkout(Util.getData(pData[7], 3), item_left_safetybelt);
        checkout(Util.getData(pData[7], 2), item_acc);
        checkout(Util.getData(pData[7], 1), item_reverse);
        checkout(Util.getData(pData[7], 0), item_light);
        checkout(Util.getData(pData[8], 7), item_instant_oil);
        checkout(Util.getData(pData[8], 6), item_average_oil);
        if(Util.getData(pData[9], 7) == 1)
            hasAngle = true;
        else
            hasAngle = false;
        checkout(Util.getData(pData[10], 7), item_water_temp);
        checkout(Util.getData(pData[10], 6), item_env_temp);
        checkout(Util.getData(pData[10], 5), item_oil_temp);
        checkout(Util.getData(pData[11], 7), item_rotation);
        checkout(Util.getData(pData[11], 6), item_volt);
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0xFF);
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    ArrayList<ICarInfoItem> item_lightbub = null;
    int[] lightbub_string = {
            R.string.raise_lightbub1,
            R.string.raise_lightbub2,
            R.string.raise_lightbub3,
            R.string.raise_lightbub4,
            R.string.raise_lightbub5,
            R.string.raise_lightbub6,
            R.string.raise_lightbub7};

    ICarInfoItem item_rain_brush = new CarInfoItem();

    ICarInfoItem item_instant_speed = new CarInfoItem();
    ICarInfoItem item_average_speed = new CarInfoItem();

    ICarInfoItem item_total_trip = new CarInfoItem();
    ICarInfoItem item_available_trip = new CarInfoItem();
    ICarInfoItem item_trip_a = new CarInfoItem();
    ICarInfoItem item_trip_b = new CarInfoItem();

    ICarInfoItem item_left_safetybelt = new CarInfoItem();
    ICarInfoItem item_right_safetybelt = new CarInfoItem();
    ICarInfoItem item_acc = new CarInfoItem();
    ICarInfoItem item_light = new CarInfoItem();
    ICarInfoItem item_reverse = new CarInfoItem();
    ICarInfoItem item_handpark = new CarInfoItem();

    ICarInfoItem item_instant_oil = new CarInfoItem();
    ICarInfoItem item_average_oil = new CarInfoItem();
    ICarInfoItem item_water_temp = new CarInfoItem();
    ICarInfoItem item_env_temp = new CarInfoItem();
    ICarInfoItem item_oil_temp = new CarInfoItem();
    ICarInfoItem item_rotation = new CarInfoItem();
    ICarInfoItem item_volt = new CarInfoItem();
    ICarInfoItem item_pulses_one = new CarInfoItem();		//轮胎一圈的脉冲数
    ICarInfoItem item_pulses_lf = new CarInfoItem();		//左前脉冲数
    ICarInfoItem item_pulses_rf = new CarInfoItem();		//右前脉冲数
    ICarInfoItem item_pulses_lr= new CarInfoItem();		//左后脉冲数
    ICarInfoItem item_pulses_rr = new CarInfoItem();		//右后脉冲数
    ICarInfoItem item_skylight = new CarInfoItem();		//天窗
    ICarInfoItem item_front_port_car_door_lock = new CarInfoItem();		//前左车门锁车状态
    ICarInfoItem item_front_right_car_door_lock = new CarInfoItem();		//前右车门锁车状态
    ICarInfoItem item_rear_port_car_door_lock = new CarInfoItem();		//后左车门锁车状态
    ICarInfoItem item_rear_right_car_door_lock = new CarInfoItem();		//后右车门锁车状态

    ICarInfoItem info_available_oil = new CarInfoItem();//剩余油量

    ICarInfoItem info_0x4000 = new CarInfoItem();//电机功率
    ICarInfoItem info_0x4001 = new CarInfoItem();//其他系统功率
    ICarInfoItem info_0x4002 = new CarInfoItem();//平均能耗
    ICarInfoItem info_0x4004 = new CarInfoItem();//剩余里程
    ICarInfoItem info_0x4006 = new CarInfoItem();//电池电量
    ICarInfoItem info_0x4007 = new CarInfoItem();//最近一次充电值
    ICarInfoItem info_0x4008 = new CarInfoItem();//最近一次充电后的行驶

    ICarInfoItem info_0x4100 = new CarInfoItem();//序号
    ICarInfoItem info_0x4101 = new CarInfoItem();//时间
    ICarInfoItem info_0x4102 = new CarInfoItem();//月
    ICarInfoItem info_0x4103 = new CarInfoItem();//日
    ICarInfoItem info_0x4104 = new CarInfoItem();//时
    ICarInfoItem info_0x4105 = new CarInfoItem();//分
    ICarInfoItem info_0x4106 = new CarInfoItem();//节能等级
    ICarInfoItem info_0x4107 = new CarInfoItem();//里程
    ICarInfoItem info_0x4109 = new CarInfoItem();//能耗

    private void checkout(int hasFunc, final ICarInfoItem object){
        if(hasFunc == 1){
            if(!myCarInfoList.contains(object)) {
                myCarInfoList.add(object);
            }
        }
    }

    public ArrayList<ICarInfoItem> getCarInfoList(){
        return myCarInfoList;
    }

    private void readInfoListItem(byte[] pData, int size){
        if(myCarInfoList ==null) 	{
            myCarInfoList =new ArrayList<ICarInfoItem>();
        }
        if(pData[2] == 0x01){
            if(item_lightbub == null){
                item_lightbub = new ArrayList<>();
                for(int i=0; i<7; i++){
                    ICarInfoItem item_temp = new CarInfoItem();
                    item_temp.setTitle(getStr(lightbub_string[i]));
                    item_temp.setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
                    item_lightbub.add(item_temp);
                }
            }else{
                for(int i=0; i<7; i++){
                    item_lightbub.get(i).setTitle(getStr(lightbub_string[i]));
                    item_lightbub.get(i).setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
                }
            }
        }
        if(pData[2] == 0x02){
            item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
            if(Util.getData(pData[3], 0, 2) == 0)
                item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
            else
                item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
                        +getStr(R.string.raise_rank));
        }
        if(pData[2] == 0x03){
            item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
            item_instant_speed.setValue(Util.get2byteToInt(pData[4],pData[3])/100 + "KM/H");
            item_average_speed.setTitle(getStr(R.string.raise_average_speed));
            item_average_speed.setValue(Util.get2byteToInt(pData[6],pData[5])/100 + "KM/H");

        }
        if(pData[2] == 0x04){
            item_total_trip.setTitle(getStr(R.string.raise_total_trip));
            item_total_trip.setValue(Util.get3byteToInt(pData[5],pData[4],pData[3]) + "KM");
            item_available_trip.setTitle(getStr(R.string.raise_available_trip));
            item_available_trip.setValue(Util.get2byteToInt(pData[7],pData[6]) + "KM");
            item_trip_a.setTitle(getStr(R.string.trip_a));
            item_trip_a.setValue(Util.get3byteToInt(pData[10],pData[9],pData[8]) + "KM");
            item_trip_b.setTitle(getStr(R.string.trip_b));
            item_trip_b.setValue(Util.get3byteToInt(pData[13],pData[12],pData[11]) + "KM");
        }
        if(pData[2] == 0x06){
            item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
            item_left_safetybelt.setValue(Util.getData(pData[3], 5) == 1?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
            item_right_safetybelt.setValue(Util.getData(pData[3], 4) == 1?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_acc.setTitle(getStr(R.string.raise_acc));
            item_acc.setValue(Util.getData(pData[3], 3)==1 ? "ON" : "OFF");
            item_light.setTitle(getStr(R.string.raise_jmc_light));
            item_light.setValue(Util.getData(pData[3], 2)==1 ? "ON" : "OFF");
            item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
            item_reverse.setValue(Util.getData(pData[3], 1)==1 ?
                    getStr(R.string.raise_jmc_rev_1): getStr(R.string.raise_jmc_rev_0));
            item_handpark.setTitle(getStr(R.string.raise_handpark));
            item_handpark.setValue(Util.getData(pData[3], 0)==1 ? "ON" : "OFF");
        }
        if(pData[2] == 0x07){
            item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
            item_instant_oil.setValue((Util.get2byteToInt(pData[4],pData[3])/10) + "L/100Km");
            item_average_oil.setTitle(getStr(R.string.raise_average_oil));
            item_average_oil.setValue((Util.get2byteToInt(pData[6],pData[5])/10) + "L/100Km");
        }
        if(pData[2] == 0x09){
            item_water_temp.setTitle(getStr(R.string.raise_water_temp));
            item_water_temp.setValue((pData[3] - 40) + "℃");
            item_env_temp.setTitle(getStr(R.string.raise_env_temp));
            item_env_temp.setValue((pData[4] - 40) + "℃");
            item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
            item_oil_temp.setValue((pData[5] - 40) + "℃");
//			checkout(1, item_water_temp);
//			checkout(1, item_env_temp);
//			checkout(1, item_oil_temp);
        }
        if(pData[2] == 0x0A){
            item_rotation.setTitle(getStr(R.string.raise_rotaion));
            item_rotation.setValue( (Util.get2byteToInt(pData[4],pData[3])/4) + "rpm");
//			checkout(1, item_rotation);
        }
        if(pData[2] == 0x0B){
            item_volt.setTitle(getStr(R.string.raise_volt));
            item_volt.setValue( (Util.get2byteToInt(pData[4],pData[3])/1000) + "V");
//			checkout(1, item_volt);
        }
        if(pData[2] == 0x0C){
            item_pulses_one.setTitle(getStr(R.string.pulses_per_tire));
            item_pulses_one.setValue( (Util.get2byteToInt(pData[4],pData[3]))+"");
            item_pulses_lf.setTitle(getStr(R.string.pulses_left_front));
            item_pulses_lf.setValue( (Util.get2byteToInt(pData[6],pData[5]))+"");
            item_pulses_rf.setTitle(getStr(R.string.pulses_right_front));
            item_pulses_rf.setValue( (Util.get2byteToInt(pData[8],pData[7]))+"");
            item_pulses_lr.setTitle(getStr(R.string.pulses_left_rear));
            item_pulses_lr.setValue( (Util.get2byteToInt(pData[10],pData[9]))+"");
            item_pulses_rr.setTitle(getStr(R.string.pulses_right_rear));
            item_pulses_rr.setValue( (Util.get2byteToInt(pData[12],pData[11]))+"");
            if(myCarInfoList == null) {
                myCarInfoList = new ArrayList<ICarInfoItem>();
            }
            checkout(1, item_pulses_one);
            checkout(1, item_pulses_lf);
            checkout(1, item_pulses_rf);
            checkout(1, item_pulses_lr);
            checkout(1, item_pulses_rr);
        }
        if(pData[2] == 0x0D){
            item_skylight.setTitle(getStr(R.string.skylight));
            if (Util.getData(pData[3], 6,7)== 1){
                item_skylight.setValue(getStr(R.string.totally_open));
            }else if(Util.getData(pData[3], 6,7)== 2){
                item_skylight.setValue(getStr(R.string.all_of));
            } else {
                item_skylight.setValue(getStr(R.string.half));
            }
            item_front_port_car_door_lock.setTitle(getStr(R.string.front_port_car_door_lock));
            item_front_port_car_door_lock.setValue(Util.getData(pData[3], 5)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_front_right_car_door_lock.setTitle(getStr(R.string.front_right_car_door_lock));
            item_front_right_car_door_lock.setValue(Util.getData(pData[3], 4)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_rear_port_car_door_lock.setTitle(getStr(R.string.rear_port_car_door_lock));
            item_rear_port_car_door_lock.setValue(Util.getData(pData[3], 3)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_rear_right_car_door_lock.setTitle(getStr(R.string.rear_right_car_door_lock));
            item_rear_right_car_door_lock.setValue(Util.getData(pData[3], 2)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            checkout(1, item_skylight);
            checkout(1, item_front_port_car_door_lock);
            checkout(1, item_front_right_car_door_lock);
            checkout(1, item_rear_port_car_door_lock);
            checkout(1, item_rear_right_car_door_lock);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void initInfoItem(){
        if(item_lightbub == null){
            item_lightbub = new ArrayList<>();
        }
        for(int i=0; i<7; i++){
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
        item_pulses_one.setTitle(getStr(R.string.pulses_per_tire));
        item_pulses_lf.setTitle(getStr(R.string.pulses_left_front));
        item_pulses_rf.setTitle(getStr(R.string.pulses_right_front));
        item_pulses_lr.setTitle(getStr(R.string.pulses_left_rear));
        item_pulses_rr.setTitle(getStr(R.string.pulses_right_rear));
        item_front_port_car_door_lock.setTitle(getStr(R.string.front_port_car_door_lock));
        item_front_right_car_door_lock.setTitle(getStr(R.string.front_right_car_door_lock));
        item_rear_port_car_door_lock.setTitle(getStr(R.string.rear_port_car_door_lock));
        item_rear_right_car_door_lock.setTitle(getStr(R.string.rear_right_car_door_lock));

        info_0x4000.setTitle(getStr(R.string.xbs_bnbn_mechine));
        info_0x4001.setTitle(getStr(R.string.other_system_power));
        info_0x4002.setTitle(getStr(R.string.xbs_bnbn_energy));
        info_0x4004.setTitle(getStr(R.string.hw_jh_remind_mile));
        info_0x4006.setTitle(getStr(R.string.bnr_ht_battyer));
        info_0x4007.setTitle(getStr(R.string.last_charge_value));
        info_0x4008.setTitle(getStr(R.string.mileage_last_charge));

        info_0x4100.setTitle(getStr(R.string.number));
        info_0x4101.setTitle(getStr(R.string.rzc_time));
        info_0x4106.setTitle(getStr(R.string.energy_saving_level));
        info_0x4107.setTitle(getStr(R.string.trip));
        info_0x4109.setTitle(getStr(R.string.energy_consumption));
    }

    /**
     * 发送导航信息
     * @param intent 高德地图广播
     */
    private static final int BEGIN_NAVIGATION = 8;
    @Override
    public void NaviInfoChange(Intent intent) {
        super.NaviInfoChange(intent);
        if(AutoCanBusType.eCBT_RAISE_DF_21_YX!=CanApp.getCanBusType()) {
            return;
        }
        if(intent.getIntExtra("KEY_TYPE",0) != 10001){
            return;
        }
        int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);//获取转向
        Log.e(TAG, "Direction:"+naviDirection);
        int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
        Log.e(TAG, "state:"+state);
        int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
        byte[] data = new byte[7];
        data[0] = (byte) 0x94;  //指令
        data[1] = (byte) 0x05;  //长度
        data[2] = (byte) getNaviDirection(naviDirection);
        data[3] = (byte) (remainDistance >> 16);   //转向距离高字节
        data[4] = (byte) (remainDistance >> 8);    //转向距离中字节
        data[5] = (byte) (remainDistance & 0xFF);  //转向距离低字节
        data[6] = (byte) ((state==BEGIN_NAVIGATION)?0x01:0x00);//导航状态 0x00退出 0x01正在导航
        sendCmdToCan(data, data.length);
    }

    private int getNaviDirection(int direction){
        int ndirection = 0x00;
        if (direction == 9) {//直行图标
            ndirection = 0x01;
        }
        else if (direction == 5) {//右前方图标
            ndirection = 0x05;
        }
        else if (direction == 3) {//右转图标
            ndirection = 0x03;
        }
        else if (direction == 7) {//右后方图标
            ndirection = 0x09;
        }
        else if (direction == 8) {//左转掉头图标
            ndirection = 0x06;
        }
        else if (direction == 6) {//左后方图标
            ndirection = 0x08;
        }
        else if (direction == 2) {//左转图标
            ndirection = 0x2;
        }
        else if (direction == 7) {//左前方图标
            ndirection = 0x04;
        }
        else if (direction == 12) {//+驶出环岛图标，右侧通行地区的逆时针环岛
            ndirection = 0x0D;
        }
        else if (direction == 18) {//驶出环岛图标，左侧通行地区的顺时针环岛
            ndirection = 0x0D;
        }
        else if (direction == 15) {//到达目的地图标
            ndirection = 0x0F;
        }
        return ndirection;
    }
}
