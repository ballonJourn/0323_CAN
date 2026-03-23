package com.hcn.autocan.raise.SWM;

import android.annotation.SuppressLint;
import android.carsource.McuConstant;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ScrollView;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2019/10/31
 * Description:斯威G10
 * 20200422:+20款潍柴U70
 */
public class SwmG01Decoder extends CanDataBaseDecorder {

    CanBaseData mCanbusData;
    SharedPreferencesUtil mSharedPreferencesUtil = null;

    int[][] mG10Menu={
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air_set, R.string.main_carAir },
            {R.drawable.can_panorama, R.string.panoram},
    };

    int[][] menu_no_360={
            { R.drawable.can_air_set, R.string.main_carAir },
            { R.drawable.can_info, R.string.main_carinfo },
    };

    int[][] Menu_Info = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air_set, R.string.main_carAir },
            {R.drawable.can_panorama, R.string.panoram},
            {R.drawable.can_info, R.string.main_carinfo}};

    int[][] menu_set_air= {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
    };
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    // 空调
    private IAir air_obj;
    private IAir air_obj_rear;

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    CanMessageWindow nCanMessageWindow = null;
    int [] VISIBLE_ID= {
            R.id.air_set_auto,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_left_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };
    int [] AIR_INVISIBLE_ID= {
            R.id.air_set_ac_max,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
    };

    int [] VISIBLE_ID_RU = {
            R.id.air_set_auto,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_left_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_rear,

    };

    int [] VISIBLE_ID_REAR = {
            R.id.air_set_left_heat_rear,
            R.id.air_set_right_heat_rear,
    };

    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_air_off_on_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_auto_rear,
    };

    int [] VISIBLE_ID_U70= {
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_left_chair_wind,
            R.id.air_set_left_heat,

    };

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        // TODO Auto-generated method stub
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if(imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if(imageID == R.drawable.can_panorama){
            handle360Video(true);
            //
            byte[] data = new byte[3];
            data[0] = (byte) 0xA7;
            data[1] = 0x01;
            data[2] = 0x01;
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70) {
            return menu_no_360;
        }

        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SWM_21G01){
            return menu_set_air;
        }
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SWM_23G03){
            return Menu_Info;
        }
        return mG10Menu;
    }

    Context mContext;
    public SwmG01Decoder(Context mContext) {
        super(mContext);
        this.mContext=mContext;
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        mCanbusData = new CanBaseData() {};
        //
        air_obj=new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70){
            air_obj.setVisibleID(VISIBLE_ID_U70);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_22G01
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_P_22G05) {
            air_obj.setVisibleID(VISIBLE_ID_RU);
            air_obj.setVisibleID_REAR(VISIBLE_ID_REAR);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_23G03 ){
            init9105CarInfo();
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70 ){
            mRadarVedioView.SetRadarDisplay(0, false);
            initCarInfo();
        }else {
            mRadarVedioView.SetRadarDisplay(2, true);
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout().findViewById(
                                    R.id.layout_backcar_button);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;
                            ImageButton camera_close =
                                    (ImageButton) mRadarVedioView.getLayout().findViewById(
                                            R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                                    R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            Button btn_temp;
                            //
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button1);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.normal_front_vedio);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button2);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.normal_rear_vedio);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button3);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.front_tyre_angle);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button4);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.rear_tyre_angle);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button5);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.front_overlook);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button6);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.rear_overlook);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button7);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.left_overlook);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button8);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.right_overlook);
                            //
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button9);
                            btn_temp.setTextSize(20.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.support_line);
                            myHandler.sendEmptyMessage(UPDATE_SLINE);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button10);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.right_video_mode);
                            myHandler.sendEmptyMessage(UPDATE_3DSPEED);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button11);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.left_video_mode);
                            myHandler.sendEmptyMessage(UPDATE_SINGLE_BACKCAR);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button12);
                            btn_temp.setTextSize(20.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.both_sides_mode);
                            myHandler.sendEmptyMessage(UPDATE_3DSURROUND);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button13);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.both_sides_mode);
                            myHandler.sendEmptyMessage(UPDATE_OVERSPEED);

                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button14);
                            btn_temp.setTextSize(16.0f);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.str_automatic_calibration);
                            myHandler.sendEmptyMessage(UPDATE_OVERSPEED);

                            myHandler.removeMessages(DISMISS_ICON);
                            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            break;
                        case MotionEvent.ACTION_MOVE:

                            break;
                        case MotionEvent.ACTION_UP:

                            break;
                        default:
                            break;
                    }

                }
            });
            initSetting();
            nCanMessageWindow = new CanMessageWindow(R.layout.can_warning_layout);
            nCanMessageWindow.setTextSize(20);
        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("90022A00");
    }

    @Override
    public IAir getAirBean_rear(){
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
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]&0xFF){
            case 0x20:
                //旋钮
                if(pData[2] == (byte)0x83){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CW);

                }else if(pData[2] == (byte)0x84){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CCW);
                }else {
                    //按键
                    if (pData[3] == 0x01) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else if (pData[3] == 0x00) {
                        handleSWCRelease(mCurrentSWCKeyCode);
                        prekeycode = 0x00;
                    }
                }
                break;
            case 0x21:
                readAirInfo(pData);
                break;
            case 0x22:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70) {
                    readRadarInfo(pData);
                }
                break;
            case 0x25:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_23G03 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_22G01) {
                    readBasicInfo(pData);
                }
                break;
            case 0x27:
                mCanbusData.outdoortemp = (pData[2]) + CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x29:
                if(mSLINE == 1 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_23G03){
                    readAngleInfo(pData);
                }
                break;
            case 0x2A:
                readAirType(pData,size);
                break;
            case 0x2B:
                readNewEnergyStatus(pData);
                break;
            case 0x2C:
                readNewEnergyMessage(pData);
                break;
            case 0x2D:
                readCarInfo0X2D(pData);
                break;
            case 0x30:
                readVersion(pData,size);
                break;
            case 0x41:
                readSettingInfo(pData);
                break;
            case 0x42://全景信息
                read360Info(pData,size);
                break;
            case 0x44://DVR信息(目前不做)

                break;

            case 0x7D:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70){
                    readCarInfo(pData);
                }else {
                    if (pData[2] == 0x05) {
                        readDoorInfo(pData);
                    }
                }
                break;
            default:
                break;
        }
        return false;
    }


    ICarInfoItem item2D01 = new CarInfoItem();
    ICarInfoItem item2D02 = new CarInfoItem();
    ICarInfoItem item2D03 = new CarInfoItem();
    private void readCarInfo0X2D(byte[] pData) {
        try {
            item2D01.setTitle(getStr(R.string.discharge_prohibition_reason));
            if (Util.getData(pData[2],0,7) == 0){
                item2D01.setValue(getStr(R.string.ODB_Normal));
            } else if (Util.getData(pData[2],0,7) == 1) {
                item2D01.setValue(getStr(R.string.vehicle_fault));
            } else if (Util.getData(pData[2],0,7) == 2) {
                item2D01.setValue(getStr(R.string.whole_vehicle_not_allowed));
            }
            if (!myCarInfoList.contains(item2D01)) {
                myCarInfoList.add(item2D01);
            }
            item2D02.setTitle(getStr(R.string.obc_discharge_status));
            if (Util.getData(pData[3],0,7) == 0){
                item2D02.setValue(getStr(R.string.standby));
            } else if (Util.getData(pData[3],0,7) == 1) {
                item2D02.setValue(getStr(R.string.reserve));
            } else if (Util.getData(pData[3],0,7) == 2) {
                item2D02.setValue(getStr(R.string.plug_recognition_in_progress));
            } else if (Util.getData(pData[3],0,7) == 3) {
                item2D02.setValue(getStr(R.string.requesting_discharge));
            } else if (Util.getData(pData[3],0,7) == 4) {
                item2D02.setValue(getStr(R.string.discharging));
            } else if (Util.getData(pData[3],0,7) == 5) {
                item2D02.setValue(getStr(R.string.stop_discharge));
            } else if (Util.getData(pData[3],0,7) == 6) {
                item2D02.setValue(getStr(R.string.discharge_fault));
            } else if (Util.getData(pData[3],0,7) == 7) {
                item2D02.setValue(getStr(R.string.reserve));
            }
            if (!myCarInfoList.contains(item2D02)) {
                myCarInfoList.add(item2D02);
            }
            item2D03.setTitle(getStr(R.string.cc_status));
            if (Util.getData(pData[4],0,7) == 1){
                item2D03.setValue("No Connect");
            } else if (Util.getData(pData[4],0,7) == 2) {
                item2D03.setValue("Hair Connect");
            } else if (Util.getData(pData[4],0,7) == 3) {
                item2D03.setValue(getStr(R.string.slow_charging)+" Connect");
            } else if (Util.getData(pData[4],0,7) == 4) {
                item2D03.setValue("CC To Gend");
            } else if (Util.getData(pData[4],0,7) == 5) {
                item2D03.setValue("Discharge Connect");
            } else if (Util.getData(pData[4],0,7) == 6) {
                item2D03.setValue(getStr(R.string.charging_gun_connected));
            } else if (Util.getData(pData[4],0,7) == 7) {
                item2D03.setValue(getStr(R.string.reserve));
            }
            if (!myCarInfoList.contains(item2D03)) {
                myCarInfoList.add(item2D03);
            }
            mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
            NotifyUI(mCanbusData, 0);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private void read360Info(byte[] pData, int size){
        if (Util.getData(pData[2],0,7)==0) {
            handle360Video(false);
        }else {
            handle360Video(true);
        }
    }
    private int airType = 0;
    private void readAirType(byte[] pData, int size){
        airType = (pData[2] & 0xff);
    }

    private void readNewEnergyStatus(byte[] pData){
        switch(pData[2] & 0xff) {
            case 0x11:
                item0xC611.setItemIndex(Util.getData(pData[3], 0));
                break;
            case 0x12:
                item0xC612.setItemIndex(Util.getData(pData[3],0,7));
                break;
            case 0x13:
                itemC613.setItemIndex(Util.getData(pData[3], 0));
                break;
            case 0x14:
                item0xC614.setItemIndex(Util.getData(pData[3],0));
                break;
            case 0x15:
                item0xC615.setItemIndex(Util.getData(pData[3], 0));
                break;
            case 0x16:
                item0xC616.setItemIndex(Util.getData(pData[3], 0));
                break;
            case 0x17:
                itemC617h.setItemIndex(Util.getData(pData[3],0,7));
                itemC617m.setItemIndex(Util.getData(pData[4],0,7));
                break;
            case 0x18:
                if (Util.getData(pData[3],0,7) == 1 || Util.getData(pData[3],0,7) == 2){
                    nCanMessageWindow.strWarning=getStr(R.string.vehicle_discharge_prohibited);
                    nCanMessageWindow.Refresh(MyContants.CanMessageWindowNoHide); // 参数为-1表示不自动消失
                }else {
                    nCanMessageWindow.HideMsg();
                }

            default:
                // Handle the default case if needed
                break;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);


    }
    private void readNewEnergyMessage(byte[] pData){
        itemTotalRange.setValue(Util.get2byteToInt(pData[2],pData[3]) + getStr(R.string.xbs_bnbn_unitkm));
        itemHEVRemainingRange.setValue(Util.get2byteToInt(pData[4],pData[5]) + getStr(R.string.xbs_bnbn_unitkm));
        itemPureElectricRemainingRange.setValue(Util.get2byteToInt(pData[6],pData[7]) + getStr(R.string.xbs_bnbn_unitkm));
        itemFuelConsumption.setValue(Util.get2byteToInt(pData[8],pData[9])/10f + getStr(R.string.liter));
        itemElectricityConsumption.setValue(Util.get2byteToInt(pData[10],pData[11])/10f + getStr(R.string.kilowatt_hour_short));
        itemSOC.setValue(Util.get2byteToInt(pData[12],pData[13])/10f + getStr(R.string.xbs_bnbn_unit_bfb));

        itemCarStatus.setValue((pData[14]&0xff)==0?getStr(R.string.vehicle_stationary):getStr(R.string.vehicle_moving));
        itemDischargePower.setValue((pData[15]&0xff)/10f+getStr(R.string.xbs_bnbn_unitkw));
        itemDischargeCapacity.setValue((pData[16]&0xff)/10f+getStr(R.string.kilowatt_hour));
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }



    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        if(keycode == prekeycode) {
            return;
        }
        prekeycode = keycode;

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch(keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x83:
                break;
            case 0x84:
                break;
            case 0x85:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x86:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
        byte[] data = new byte[5];
        data[0] = (byte) 0xA5;
        data[1] = 0x03;
        data[2] = 0x01;
        data[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        data[4] = (byte) (RadioInfoData.RadioInfo_Freq>>8 & 0xff);
        sendCmdToCan(data, data.length);
        return false;
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        byte[] data = new byte[5];
        data[0] = (byte) 0xA5;
        data[1] = 0x03;
        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
            data[2] = 0x22;
            sendCmdToCan(data,data.length);
        }
        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL){
            data[2] = 0x21;
            sendCmdToCan(data,data.length);
        }
        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING){
            data[2] = 0x20;
            sendCmdToCan(data,data.length);
        }
        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
            sendSourceInfo(preSource);
        }
        /*
        if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
            data[2] = 0x23;
            sendCmdToCan(data,data.length);
        }
        */
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    //记录通话前的源
    private int preSource=0;
    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
        sendSourceInfo(curMode);
    }

    private void sendSourceInfo(int curMode){
        byte[] data = new byte[5];
        switch (curMode) {
            case AppMode.TUNER:
                preSource = AppMode.TUNER;
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                preSource = AppMode.MUSIC;
                data[0] = (byte) 0xA5;
                data[1] = 0x03;
                data[2] = 0x04;
                data[3] = 0x00;
                data[4] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.AUX:
                preSource = AppMode.AUX;
                data[0] = (byte) 0xA5;
                data[1] = 0x03;
                data[2] = 0x08;
                data[3] = 0x00;
                data[4] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.BTA2DP:
                preSource = AppMode.BTA2DP;
                data[0] = (byte) 0xA5;
                data[1] = 0x03;
                data[2] = 0x05;
                data[3] = 0x00;
                data[4] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case POWER_OFF:
                preSource = POWER_OFF;
                data[0] = (byte) 0xA5;
                data[1] = 0x03;
                data[2] = 0x00;
                data[3] = 0x00;
                data[4] = 0x00;
                sendCmdToCan(data, data.length);
                break;
        }
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70) {
            return;
        }

        sendCarType();

        Calendar mCalendar = Calendar.getInstance();
        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv,android.provider.Settings.System.TIME_12_24);

        byte[] time = new byte[9];
        time[0] = (byte) 0xA6;
        time[1] = 0x07;
        time[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
        time[3] = (byte) (mCalendar.get(Calendar.MONTH)+1);
        time[4] = (byte) mCalendar.get(Calendar.DATE);
        if(strTimeFormat.equals("24")) {
            time[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            time[8] = 0x01;
        }else{
            time[5] = (byte) mCalendar.get(Calendar.HOUR);
            time[8] = 0x00;
        }
        time[6] = (byte) mCalendar.get(Calendar.MINUTE);
        time[7] = (byte) mCalendar.get(Calendar.SECOND);
        sendCmdToCan(time, time.length);
    }

    private void sendCarType() {
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SWM_19G01){
            sendStringCmd("EE0101");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_22G01){
            sendStringCmd("EE0102");
        }
    }

    @Override
    public void NaviInfoChange(Intent intent) {
        super.NaviInfoChange(intent);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_WEICHAI_U70) {
            return;
        }
        if(intent.getIntExtra("KEY_TYPE",0) != 10001){
            return;
        }
        byte[] data = new byte[6];
        data[0] = (byte) 0x94;
        data[1] = 0x04;
        int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
        data[2] = (byte) getNaviDirection(naviDirection);
        int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
        data[3] = (byte) (remainDistance >> 16);
        data[4] = (byte) (remainDistance >> 8);
        data[5] = (byte) (remainDistance&0xFF);
        sendCmdToCan(data, data.length);
    }

    private int getNaviDirection(int direction){
        int ndirection = 0;
        if (direction == 9) {//直行图标
            ndirection = 1;
        }
        else if (direction == 5) {//右前方图标
            ndirection = 5;
        }
        else if (direction == 3) {//右转图标
            ndirection = 3;
        }
        else if (direction == 7) {//右后方图标
//            ndirection = 3;
        }
        else if (direction == 8) {//左转掉头图标
            ndirection = 4;
        }
        else if (direction == 6) {//左后方图标
//            ndirection = 5;
        }
        else if (direction == 2) {//左转图标
            ndirection = 2;
        }
        else if (direction == 7) {//左前方图标
            ndirection = 4;
        }else if (direction == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
            ndirection = 6;
        }
        else if (direction == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
            ndirection = 6;
        }
        return ndirection;
    }

    //空调信息与控制
    @Override
    public IAir getAirBean()
    {
        if(air_obj==null)
        {
            air_obj=new AIR();
        }
        return air_obj;
    }

    @Override
    public CanAirWindowDisp getAirWindow()
    {
        if(mAirView==null)
        {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
    }

    private void readAirInfo(byte[] pData){
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[2]&0xFF);
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SWM_21G01
                || (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_P_22G05
                && airType == 0) ){
            air_obj.setLeftTemp(getTemp_21G01(pData[3] & 0xFF));
            air_obj.setRightTemp(getTemp_21G01(pData[4] & 0xFF));
        }else {
            air_obj.setLeftTemp(getTemp(pData[3] & 0xFF));
            air_obj.setRightTemp(getTemp(pData[4] & 0xFF));
        }

        air_obj.windMode(getWindMode(pData[5]&0xFF));
        air_obj.airPower(Util.getData(pData[6],7));
        air_obj.AC(Util.getData(pData[6],6));
        if(Util.getData(pData[6],5)==0){
            air_obj.cycleMode(2);
        }else if(Util.getData(pData[6],5)==1){
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[6],3));
        air_obj.rearDisFog(Util.getData(pData[6],1));
        air_obj.frontDisFog(Util.getData(pData[6],0));

        air_obj.leftChairWind(Util.getData(pData[7],6, 7 ));
        air_obj.leftChairHeat(Util.getData(pData[7],4, 5 ));
        air_obj.rightChairHeat(Util.getData(pData[7],0,1));
        if( (pData[1] & 0xff) >= 7 ) {
            air_obj_rear.leftChairHeat(Util.getData(pData[8], 4, 5));
            air_obj_rear.rightChairHeat(Util.getData(pData[8], 0, 1));
        }

        if (Util.getData(pData[6],4) == 1 && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private String getTemp(int data){
        String result = "";
        if(data == 0x01){
            result="LO";
        }else if(data == 0xFF){
            result="HI";
        }else{
            result = (data*0.5f) + CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
        }
        return result;
    }
    private String getTemp_21G01(int data){
        String result = "";
        if(data == 0x01){
            result="LO";
        }else if(data == 0xFF){
            result="HI";
        }else{
            result = (data-18) + CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
        }
        return result;
    }
    private int getWindMode(int data){
        int result = 0;
        switch (data){
            case 1:
                result = MyContants.WM_PARALLEL;
                break;
            case 2:
                result = MyContants.WM_PARALLEL_DOWN;
                break;
            case 3:
                result = MyContants.WM_DOWN;
                break;
            case 4:
                result = MyContants.WM_UP_DOWN;
                break;
            case 5:
                result = MyContants.WM_UP;
                break;
        }
        return result;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[8];
        cmdByte[0]=(byte) 0xC7;
        cmdByte[1]=(byte) 0x06;
        cmdByte[2]=0x00;
        cmdByte[4]=0x00;
        cmdByte[5]=0x00;
        cmdByte[6]=0x00;
        cmdByte[7]=0x00;
        switch(v.getId())
        {
            case R.id.air_set_air_off_on:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[2]=(byte) (0x01<<7);
                }
                break;
            case R.id.air_set_left_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[7]=(byte) (0x01);
                }
                break;
            case R.id.air_set_ac:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[2]=(byte) (0x01<<1);
                }
                break;
            case R.id.air_set_auto:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[2]=(byte) (0x01<<5);
                }
                break;
            case R.id.air_set_dual:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[3]=(byte) (0x01<<3);
                }
                break;
            case R.id.air_set_fornt_heat_sp:

                break;
            case R.id.air_set_fornt_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[2]=(byte) (0x01<<4);
                }
                break;
            case R.id.air_set_back_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[3]=(byte) (0x01<<2);
                }
                break;
            case R.id.air_set_cycle_btn:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[4]=(byte) (0x01);
                }
                break;
            case R.id.air_set_wind_down:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[4]=(byte) (0x01 <<3);
                }
                break;
            case R.id.air_set_wind_palle:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[4]=(byte) (0x01 <<1);
                }
                break;
            case R.id.air_set_fan_add:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    if(air_obj.getWind_level()<7) {
                        cmdByte[3]=(byte) (0x01<<1) ;
                    }
                }
                break;
            case R.id.air_set_fan_dec:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    if(air_obj.getWind_level()>0) {
                        cmdByte[3]=(byte) (0x01) ;
                    }
                }
                break;
            case R.id.air_set_left_t_add:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[5]=(byte) (0x01<<1);
                }
                break;
            case R.id.air_set_left_t_dec:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[5]=(byte) (0x01);
                }
                break;
            case R.id.air_set_right_t_add:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[6]=(byte) (0x01<<1);
                }
                break;
            case R.id.air_set_right_t_dec:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[6]=(byte) (0x01);
                }
                break;
            case R.id.air_set_wind_pall_down:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[4]=(byte) (0x01 <<2);
                }
                break;
            case R.id.air_set_wind_up_down:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[4]=(byte) (0x01 <<4);
                }
                break;
            case R.id.air_set_left_chair_wind:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[7]=(byte) (0x01 <<2);
                }
                break;
            case R.id.air_set_wind_mode:
                if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    cmdByte[2]=(byte) (0x01<<6);
                }
                break;
            case R.id.air_set_right_heat_rear:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[7]=(byte) (0x01<<5);
                }
                break;
            case R.id.air_set_left_heat_rear:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[7]=(byte) (0x01<<4);
                }
                break;
            case R.id.air_set_right_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[7]=(byte) (0x01<<1);
                }
                break;
        }
        if(event.getAction()==MotionEvent.ACTION_UP) {
            cmdByte[2]=0x00;
            cmdByte[4]=0x00;
            cmdByte[5]=0x00;
            cmdByte[6]=0x00;
            cmdByte[7]=0x00;
            sendCmdToCan(cmdByte,cmdByte.length);
            cmdByte=null;
        }
        if(event.getAction()==MotionEvent.ACTION_DOWN)
        {
            sendCmdToCan(cmdByte,cmdByte.length);
        }

        return super.callBackOnTouch(v, event);
    }

    //版本信息
    private void readVersion(byte[] pData, int size){
        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, size-1);//
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    //原车设置项
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    //物体移动预警
    ISettingItem itemMoveThingAlarm = new SettingItem();
    //开门预警
    ISettingItem itemOpenDoorWarn = new SettingItem();
    //后方盲区检测
    ISettingItem itemRearBlindArea = new SettingItem();
    //前方碰撞预警
    ISettingItem itemFrontCrashWarn = new SettingItem();

    //车道偏离预警
    ISettingItem itemLoadSideWarn = new SettingItem();

    //主题设置
    ISettingItem itemThemeSet = new SettingItem();

    //语言设置
    ISettingItem itemLanguageSet = new SettingItem();

    //氛围灯开关
    ISettingItem itemAtmosphere = new SettingItem();

    //伴我回家
    ISettingItem itemAccompanyHome = new SettingItem();

    //转向力度调节
    ISettingItem itemTurn = new SettingItem();

    //主题管理开关
    ISettingItem itemThemeAssociation = new SettingItem();

    //自动后视镜折叠
    ISettingItem itemAutoMirror = new SettingItem();

    //亮度调节
    ISettingItem itemBrightness = new SettingItem();

    //对比度调节
    ISettingItem itemAdjustment = new SettingItem();

    //饱和度
    ISettingItem itemSatisfaction = new SettingItem();

    //前雷达开关
    ISettingItem itemFrontRadar = new SettingItem();

    //动力模式
    ISettingItem item0xC611 = new SettingItem();

    //    SOC 设置-强制保电目标
    ISettingItem item0xC612 = new SettingItem();

    //SOC 设置-保电状态
    ISettingItem itemC613 = new SettingItem();

    //能量回收强度
    ISettingItem item0xC614 = new SettingItem();

    //放电管理-车对电器放电
    //V2L
    ISettingItem item0xC615 = new SettingItem();

    //放电管理-允许启动发动
    //机（电量低于限时值）
    ISettingItem item0xC616 = new SettingItem();

    //放电管理-单次允许放电
    //时长单位——小时
    ISettingItem itemC617h = new SettingItem();

    //放电管理-单次允许放电
    //时长单位——分钟
    ISettingItem itemC617m= new SettingItem();

    //右视开关
    ISettingItem item_right_video = new SettingItem();
    ISettingItem item0xc618 = new SettingItem();
    ISettingItem item0xc619 = new SettingItem();


    private void initSetting(){
        //
        itemMoveThingAlarm.setItemTitle(getStr(R.string.things_moving_alarm));
        String[][]  strMoveThingAlarm= {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020300", "C6020301" } };
        itemMoveThingAlarm.setItemDialogStr(strMoveThingAlarm);
        //
        itemOpenDoorWarn.setItemTitle(getStr(R.string.open_door_warning));
        String[][] strOpenDoorWarn = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020400", "C6020401" } };
        itemOpenDoorWarn.setItemDialogStr(strOpenDoorWarn);

        itemRearBlindArea.setItemTitle(getStr(R.string.rear_blind_area_detect));
        String[][] strRearBlindArea = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020500", "C6020501" } };
        itemRearBlindArea.setItemDialogStr(strRearBlindArea);

        itemFrontCrashWarn.setItemTitle(getStr(R.string.front_crash_warning));
        String[][] FrontCrashWarn= {
                { getStr(R.string.hw_gm_close), getStr(R.string.sensibilty_low)
                        , getStr(R.string.sensibilty_middle) , getStr(R.string.sensibilty_high) },
                { "C6020600", "C6020601", "C6020602", "C6020603" } };
        itemFrontCrashWarn.setItemDialogStr(FrontCrashWarn);

        itemLoadSideWarn.setItemTitle(getStr(R.string.front_crash_warning));
        String[][] LoadSideWarn = {
                { getStr(R.string.hw_gm_close), getStr(R.string.sensibilty_low)
                        , getStr(R.string.sensibilty_middle) , getStr(R.string.sensibilty_high) },
                { "C6020700", "C6020701", "C6020702", "C6020703" } };
        itemLoadSideWarn.setItemDialogStr(LoadSideWarn);

        //
        itemThemeSet.setItemTitle(getStr(R.string.theme_set));
        String[][] strTheme = {
                { getStr(R.string.technology_blue), getStr(R.string.fashion_gray), getStr(R.string.classic_red) },
                { "C6020800", "C6020801", "C6020802" } };
        itemThemeSet.setItemDialogStr(strTheme);

        itemLanguageSet.setItemTitle(getStr(R.string.HDF1_Language));
        String[][] LanguageSet = {
                { getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN), getStr(R.string.Russian) ,getStr(R.string.German),getStr(R.string.Spanish),getStr(R.string.jp_Arab),getStr(R.string.korean),getStr(R.string.polski),getStr(R.string.Turkish) ,getStr(R.string.Portuguese)},
                { "C6020900", "C6020901", "C6020902", "C6020903","C6020904" , "C6020905", "C6020906", "C6020907","C6020908","C6020909" } };
        itemLanguageSet.setItemDialogStr(LanguageSet);

        itemAtmosphere.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
        String[][] Atmosphere = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020B00", "C6020B01" } };
        itemAtmosphere.setItemDialogStr(Atmosphere);

        itemAccompanyHome.setItemTitle(getStr(R.string.accompany_home_time_set));
        String[][] strAccompanyHome = {
                { getStr(R.string.hw_gm_close),"15s", "30s", "45s", "60s" },
                { "C6020C00", "C6020C01", "C6020C02", "C6020C03", "C6020C04" } };
        itemAccompanyHome.setItemDialogStr(strAccompanyHome);
        //
        itemTurn.setItemTitle(getStr(R.string.turning_strength));
        String[][] Turn = {
                { getStr(R.string.hw_bk_drive_sport), getStr(R.string.hw_bk_comfort) },
                { "C6020D01", "C6020D00" } };
        itemTurn.setItemDialogStr(Turn);

        itemThemeAssociation.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
        String[][] ThemeAssociation = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020E00", "C6020E01" } };
        itemThemeAssociation.setItemDialogStr(ThemeAssociation);

        itemAutoMirror.setItemTitle(getStr(R.string.GMAutoMirrorFolding));
        String[][] strMirror = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6020F00", "C6020F01" } };
        itemAutoMirror.setItemDialogStr(strMirror);

        itemFrontRadar.setItemTitle(getStr(R.string.front_radar_switch));
        String[][] strFrontRadar = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6021000", "C6021001" } };
        itemFrontRadar.setItemDialogStr(strFrontRadar);

        item0xC611.setItemTitle(getStr(R.string.power_mode));
        String[][] stritem0xC611 = {
                { getStr(R.string.str_electric_priority), getStr(R.string.str_Hybrid_blend) },
                { "C6021100", "C6021101" } };
        item0xC611.setItemDialogStr(stritem0xC611);

        // TODO: 2024/3/11
        item0xC612.setItemTitleRid(R.string.str_forced_battery_preservation_target);
        item0xC612.setItemTitle(getStr(R.string.str_forced_battery_preservation_target));
        item0xC612.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0xC612.setItemIndexMax(100);
        item0xC612.setItemIndexMin(0);
        item0xC612.setItemIndex(25);
        item0xC612.setShowValue("25"+getStr(R.string.xbs_bnbn_unit_bfb));


        itemC613.setItemTitle(getStr(R.string.str_power_saving_mode));
        String[][] stritemC613 = {
                { getStr(R.string.str_smart_power_protection), getStr(R.string.str_forced_protection) },
                { "C6021300", "C6021301" } };
        itemC613.setItemDialogStr(stritemC613);

        item0xC614.setItemTitle(getStr(R.string.energy_recycle_strength));
        String[][] stritem0xC614 = {
                { getStr(R.string.kmrRevesinglin2), getStr(R.string.relatively_strong) },
                { "C6021400", "C6021401" } };
        item0xC614.setItemDialogStr(stritem0xC614);

        item0xC615.setItemTitle(getStr(R.string.str_vehicle_discharging_to_appliances));
        String[][] stritem0xC615 = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6021500", "C6021501" } };
        item0xC615.setItemDialogStr(stritem0xC615);

        item0xC616.setItemTitle(getStr(R.string.str_allow_engine_start));
        String[][] stritem0xC616 = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6021600", "C6021601" } };
        item0xC616.setItemDialogStr(stritem0xC616);

        // TODO: 2024/3/11
        itemC617h.setItemTitleRid(R.string.str_duration_of_single_discharge_h);
        itemC617h.setItemTitle(getStr(R.string.str_duration_of_single_discharge_h));
        itemC617h.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemC617h.setItemIndexMin(0);
        itemC617h.setItemIndexMax(5);
        itemC617h.setItemIndex(0);
        itemC617h.setShowValue("0h");


        itemC617m.setItemTitleRid(R.string.str_duration_of_single_discharge_m);
        itemC617m.setItemTitle(getStr(R.string.str_duration_of_single_discharge_m));
        itemC617m.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemC617m.setItemIndexMin(0);
        itemC617m.setItemIndexMax(59);
        itemC617m.setItemIndex(0);
        itemC617m.setShowValue("0m");

        String[][] right_vedio =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"", ""}};
        int value = (Integer) mSharedPreferencesUtil.get("haval_right_vedio", 0);
        item_right_video.setItemDialogStr(right_vedio);
        item_right_video.setItemIndex(value);
//        mHaveRightVedio = value;
        item_right_video.setItemTitle(getStr(R.string.honda_right_video));
        item_right_video.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);


        itemBrightness.setItemTitle(getStr(R.string.str_brightness_control));
        String[][] strBrightness = {
                {"0","1","2","3","4","5","6","7","8","9"},
                {"A70150","A70151","A70152","A70153","A70154","A70155",
                        "A70156","A70157","A70158","A70159"}};
        itemBrightness.setItemDialogStr(strBrightness);

        itemAdjustment.setItemTitle(getStr(R.string.str_adjustment_contrast));
        String[][] strAdjustment = {
                {"0","1","2","3","4","5","6","7","8","9"},
                {"A70160","A70161","A70162","A70163","A70164","A70165",
                        "A70166","A70167","A70168","A70169"}};
        itemAdjustment.setItemDialogStr(strAdjustment);

        itemSatisfaction.setItemTitle(getStr(R.string.HDF1_Satisfaction));
        String[][] strSatisfaction = {
                {"0","1","2","3","4","5","6","7","8","9"},
                {"A70170","A70171","A70172","A70173","A70174","A70175",
                        "A70176","A70177","A70178","A70179"}};
        itemSatisfaction.setItemDialogStr(strSatisfaction);

        item0xc618.setItemTitle(getStr(R.string.car_model_color));
        String[][] strc618 = {
                {getStr(R.string.golf_white),getStr(R.string.golf_Lacquerblack),getStr(R.string.red),
                getStr(R.string.orange),getStr(R.string.str_gray),getStr(R.string.blue),getStr(R.string.str_silver)},
                {"C6021801","C6021802","C6021803","C6021804","C6021805","C6021806","C6021807"}
        };
        item0xc618.setItemDialogStr(strc618);

        item0xc619.setItemTitle(getStr(R.string.radar_trigger_360_panorama));
        String[][] stritem0xC619 = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "C6021900", "C6021901" } };
        item0xc619.setItemDialogStr(stritem0xC619);

        settingList.clear();

        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_SWM_21G01){
            settingList = addToSettingItem(settingList, itemThemeSet);
            settingList = addToSettingItem(settingList, itemLanguageSet);
            settingList = addToSettingItem(settingList, itemAccompanyHome);
            settingList = addToSettingItem(settingList, itemTurn);
            settingList = addToSettingItem(settingList, itemFrontRadar);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_P_22G05 ){
            settingList = addToSettingItem(settingList, itemLanguageSet);
            settingList = addToSettingItem(settingList, itemMoveThingAlarm);
            settingList = addToSettingItem(settingList, itemOpenDoorWarn);
            settingList = addToSettingItem(settingList, itemRearBlindArea);
            settingList = addToSettingItem(settingList, itemFrontCrashWarn);
            settingList = addToSettingItem(settingList, itemLoadSideWarn);
            settingList = addToSettingItem(settingList, itemAccompanyHome);
            settingList = addToSettingItem(settingList, itemTurn);
            settingList = addToSettingItem(settingList, itemAutoMirror);
            settingList = addToSettingItem(settingList, itemBrightness);
            settingList = addToSettingItem(settingList, itemAdjustment);
            settingList = addToSettingItem(settingList, itemSatisfaction);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_SWM_23G03) {
            settingList = addToSettingItem(settingList, itemLanguageSet);
            settingList = addToSettingItem(settingList, item0xC611);
            settingList = addToSettingItem(settingList, item0xC612);
            settingList = addToSettingItem(settingList, itemC613);
            settingList = addToSettingItem(settingList, item0xC614);
            settingList = addToSettingItem(settingList, item0xC615);
            settingList = addToSettingItem(settingList, item0xC616);
            settingList = addToSettingItem(settingList, itemC617h);
            settingList = addToSettingItem(settingList, itemC617m);
            settingList = addToSettingItem(settingList, item_right_video);
        } else {
            settingList = addToSettingItem(settingList, itemMoveThingAlarm);
            settingList = addToSettingItem(settingList, itemOpenDoorWarn);
            settingList = addToSettingItem(settingList, itemRearBlindArea);
            settingList = addToSettingItem(settingList, itemFrontCrashWarn);
            settingList = addToSettingItem(settingList, itemLoadSideWarn);
            settingList = addToSettingItem(settingList, itemThemeSet);
            settingList = addToSettingItem(settingList, itemLanguageSet);
            settingList = addToSettingItem(settingList, itemAtmosphere);
            settingList = addToSettingItem(settingList, itemAccompanyHome);
            settingList = addToSettingItem(settingList, itemTurn);
            settingList = addToSettingItem(settingList, itemThemeAssociation);
            settingList = addToSettingItem(settingList, itemFrontRadar);
            settingList = addToSettingItem(settingList, item0xc618);
            settingList = addToSettingItem(settingList, item0xc619);
        }


        //
        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        byte cmdArr[] = new byte[5];
        int current = 0;
        cmdArr[0] = (byte) 0xc6;
        cmdArr[1] = 0x03;
        cmdArr[2] = 0x12;
        cmdArr[3] = 0x00;
        cmdArr[4] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_forced_battery_preservation_target))) {
            current=item0xC612.getItemIndex();
            if (current > 25) {
                item0xC612.setItemIndex(current - 1);
                cmdArr[3] = (byte) (current - 1);
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            item0xC612.setShowValue(item0xC612.getItemIndex()+getStr(R.string.xbs_bnbn_unit_bfb));
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_h))) {
            cmdArr[2] = 0x17;
            current=itemC617h.getItemIndex();
            if (current > 0) {
                itemC617h.setItemIndex(current - 1);
                cmdArr[3] = (byte) (current - 1);
                cmdArr[4] = (byte) itemC617m.getItemIndex();
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            itemC617h.setShowValue(itemC617h.getItemIndex()+"h");
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_m))) {
            cmdArr[2] = 0x17;
            current=itemC617m.getItemIndex();
            if (current > 0) {
                itemC617m.setItemIndex(current - 1);
                cmdArr[3] = (byte) itemC617h.getItemIndex();
                cmdArr[4] = (byte) (current - 1);
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            itemC617m.setShowValue(itemC617m.getItemIndex()+"m");
            cmdArr = null;
        }
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        byte cmdArr[] = new byte[5];
        int current = 0;
        cmdArr[0] = (byte) 0xc6;
        cmdArr[1] = 0x03;
        cmdArr[2] = 0x12;
        cmdArr[3] = 0x00;
        cmdArr[4] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_forced_battery_preservation_target))) {
            current=item0xC612.getItemIndex();
            if (current < 70) {
                item0xC612.setItemIndex(current + 1);
                cmdArr[3] = (byte) (current + 1);
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            item0xC612.setShowValue(item0xC612.getItemIndex()+getStr(R.string.xbs_bnbn_unit_bfb));
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_h))) {
            cmdArr[2] = 0x17;
            current=itemC617h.getItemIndex();
            if (current < 5) {
                itemC617h.setItemIndex(current + 1);
                cmdArr[3] = (byte) (current + 1);
                cmdArr[4] = (byte) itemC617m.getItemIndex();
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            itemC617h.setShowValue(itemC617h.getItemIndex()+"h");
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_m))) {
            cmdArr[2] = 0x17;
            current=itemC617m.getItemIndex();
            if (current < 59) {
                itemC617m.setItemIndex(current + 1);
                cmdArr[3] = (byte) itemC617h.getItemIndex();
                cmdArr[4] = (byte) (current + 1);
                sendCmdToCan(cmdArr, cmdArr.length);
            }
            itemC617m.setShowValue(itemC617m.getItemIndex()+"m");
            cmdArr = null;
        }

    }

    private void readSettingInfo(byte[] pData){
        itemAccompanyHome.setItemIndex(Util.getData(pData[2], 5, 7));
        itemRearBlindArea.setItemIndex(Util.getData(pData[2],4));
        itemMoveThingAlarm.setItemIndex(Util.getData(pData[2],3));
        itemOpenDoorWarn.setItemIndex(Util.getData(pData[2],2));
        itemThemeSet.setItemIndex(Util.getData(pData[2],0,1));

        itemTurn.setItemIndex(Util.getData(pData[3],7));

        itemFrontCrashWarn.setItemIndex(Util.getData(pData[3],5,6));
        itemLoadSideWarn.setItemIndex(Util.getData(pData[3],3,4));

        itemAtmosphere.setItemIndex(Util.getData(pData[3],1));
        itemThemeAssociation.setItemIndex(Util.getData(pData[3],0));
        itemAutoMirror.setItemIndex(Util.getData(pData[4],0));

        if( (pData[1] & 0xff) >= 7 ){
            itemFrontRadar.setItemIndex(Util.getData(pData[8],7));
            if (Util.getData(pData[8],4,6)>=1) {
                item0xc618.setItemIndex(Util.getData(pData[8],4,6)-1);
            }
            item0xc619.setItemIndex(Util.getData(pData[8],3));

        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    //转角信息
    private void readAngleInfo(byte[] pData){
        int direction = 0;
        int eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7)==0) {//正数为右
            direction=-1;
            eps = eps/10;
        }else {
            direction=1;
            eps= (65536 - eps)/10;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    //全景响应
    private  ImageButton imgv=null;
    private ScrollView layout_360_ctrl=null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.backcar_button1:
                    sendStringCmd("A70104");
                    break;
                case R.id.backcar_button2:
                    sendStringCmd("A70105");
                    break;
                case R.id.backcar_button3:
                    sendStringCmd("A70106");
                    break;
                case R.id.backcar_button4:
                    sendStringCmd("A70107");
                    break;
                case R.id.backcar_button5:
                    sendStringCmd("A70108");
                    break;
                case R.id.backcar_button6:
                    sendStringCmd("A70109");
                    break;
                case R.id.backcar_button7:
                    sendStringCmd("A7010A");
                    break;
                case R.id.backcar_button8:
                    sendStringCmd("A7010B");
                    break;
                case R.id.backcar_button9:
                    if(mSLINE == 1) {
                        mSLINE = 0;
                        sendStringCmd("A70141");
                        CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char)0);
                    }else{
                        mSLINE = 1;
                        sendStringCmd("A70142");
                    }
                    myHandler.sendEmptyMessage(UPDATE_SLINE);
                    break;
                case R.id.backcar_button10:
                    if(m3DSPEED == 1) {
                        m3DSPEED = 0;
                        sendStringCmd("A70143");
                    }else{
                        m3DSPEED = 1;
                        sendStringCmd("A70144");
                    }
                    myHandler.sendEmptyMessage(UPDATE_3DSPEED);
                    break;
                case R.id.backcar_button11:
                    if(mSINGLE_BACKCAR == 1) {
                        mSINGLE_BACKCAR = 0;
                        sendStringCmd("A70145");
                    }else{
                        mSINGLE_BACKCAR = 1;
                        sendStringCmd("A70146");
                    }
                    myHandler.sendEmptyMessage(UPDATE_SINGLE_BACKCAR);
                    break;
                case R.id.backcar_button12:
                    if(m3DSURROUND == 1) {
                        m3DSURROUND = 0;
                        sendStringCmd("A70147");
                    }else{
                        m3DSURROUND = 1;
                        sendStringCmd("A70148");
                    }
                    myHandler.sendEmptyMessage(UPDATE_3DSURROUND);
                    break;
                case R.id.backcar_button13:
                    if(mOVERSPEED == 1) {
                        mOVERSPEED = 0;
                        sendStringCmd("A70149");
                    }else{
                        mOVERSPEED = 1;
                        sendStringCmd("A7014A");
                    }
                    myHandler.sendEmptyMessage(UPDATE_OVERSPEED);
                    break;
                case R.id.backcar_button14:
                    sendStringCmd("A7014B");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("A70100");
                    break;
                case R.id.mute_switch:
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public void sendStringCmd(String str){
        byte [] cmdArr=null;
        cmdArr= ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
    }

    private static final  int DIALOG_SHOW=1;
    private static final int DISMISS_ICON=2;
    private static final int TOAST_MSG=3;
    //
    private static final int UPDATE_SLINE=4;
    private static final int UPDATE_3DSPEED=5;
    private static final int UPDATE_SINGLE_BACKCAR=6;
    private static final int UPDATE_3DSURROUND=7;
    private static final int UPDATE_OVERSPEED=8;
    //
    private int mSLINE=0;
    private int m3DSPEED=0;
    private int mSINGLE_BACKCAR=0;
    private int m3DSURROUND=0;
    private int mOVERSPEED=0;
    private int mCalibration=0;
    @SuppressLint("HandlerLeak")
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch(msg.what){
                case TOAST_MSG:
                    break;
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl=(ScrollView) mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl=null;
                    imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    break;
                case UPDATE_SLINE:
                    Button btn9=( Button)mRadarVedioView.getLayout().findViewById(R.id.backcar_button9);
                    if(mSLINE==1){
                        btn9.setText(getStr(R.string.support_line)+"ON");
                    }else {
                        btn9.setText(getStr(R.string.support_line)+"OFF");
                    }
                    break;
                case UPDATE_3DSPEED:
                    Button btn10=( Button)mRadarVedioView.getLayout().findViewById(R.id.backcar_button10);
                    if(m3DSPEED==1){
                        btn10.setText(getStr(R.string._3d_mid_high_speed_display)+"ON");
                    }else {
                        btn10.setText(getStr(R.string._3d_mid_high_speed_display)+"OFF");
                    }
                    break;
                case UPDATE_SINGLE_BACKCAR:
                    Button btn11=( Button)mRadarVedioView.getLayout().findViewById(R.id.backcar_button11);
                    if(mSINGLE_BACKCAR==1){
                        btn11.setText(getStr(R.string.single_backcar_view)+"ON");
                    }else {
                        btn11.setText(getStr(R.string.single_backcar_view)+"OFF");
                    }
                    break;
                case UPDATE_3DSURROUND:
                    Button btn12=( Button)mRadarVedioView.getLayout().findViewById(R.id.backcar_button12);
                    if(m3DSURROUND==1){
                        btn12.setText(getStr(R.string._3d_surround)+"ON");
                    }else {
                        btn12.setText(getStr(R.string._3d_surround)+"OFF");
                    }
                    break;
                case UPDATE_OVERSPEED:
                    Button btn13=( Button)mRadarVedioView.getLayout().findViewById(R.id.backcar_button13);
                    if(mOVERSPEED==1){
                        btn13.setText(getStr(R.string.over_speed_close_function)+"ON");
                    }else {
                        btn13.setText(getStr(R.string.over_speed_close_function)+"OFF");
                    }
                    break;
            }
        };
    };

    //另一份文档的车门信息
    private void readDoorInfo(byte[] pData){
        mDoorView.mFront=Util.getData(pData[3],2);
        mDoorView.mRear=Util.getData(pData[3],3);
        mDoorView.mRearLeft=Util.getData(pData[3],4);
        mDoorView.mRearRight=Util.getData(pData[3],5);
        mDoorView.mFrontLeft=Util.getData(pData[3],6);
        mDoorView.mFrontRight=Util.getData(pData[3],7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0 ) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }

    private void readRadarInfo(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevel(pData[4]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[5]);
        mRadarVedioView.mRearMidRight =getRadarLevel(pData[6]);
        mRadarVedioView.mRearRight =getRadarLevel(pData[7]);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevel(int data){
        if(data >=1 && data <= 7){
            return 8-data;
        }else{
            return 8;
        }
    }
    public static final int MSG_CHECK_RIGHT_VIDEO = 1;
    Handler myRightVideHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case MSG_CHECK_RIGHT_VIDEO:
                    handleRightVideo(false);
                    break;
            }
        }
    };
    private void readBasicInfo(byte[] pData){


        mDoorView.mFront=Util.getData(pData[2],2);
        mDoorView.mRear=Util.getData(pData[2],3);
        mDoorView.mRearLeft=Util.getData(pData[2],4);
        mDoorView.mRearRight=Util.getData(pData[2],5);
        mDoorView.mFrontLeft=Util.getData(pData[2],6);
        mDoorView.mFrontRight=Util.getData(pData[2],7);

        int light_left = Util.getData(pData[2], 1, 1);
        int light_right = Util.getData(pData[2], 0, 0);



        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0 ) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }


        int value = (Integer) mSharedPreferencesUtil.get("haval_right_vedio", 0);
        if (value == 0) {
            return;
        }
        if (light_left == 1 && value==1) {
            handleRightVideo(true);
            myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
            return;
        }
        //左舵车 右转向灯触发右视
        if (light_right == 1 && value==1) {
            handleRightVideo(true);
            myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
            return;
        }
        myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
        myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_RIGHT_VIDEO, 2000);
    }

    //车辆信息在协议3.6里，仅添加协议pic.1的内容
    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<>();
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    ICarInfoItem itemSpeed = new CarInfoItem();
    ICarInfoItem itemSafetyBelt = new CarInfoItem();
    ICarInfoItem itemHandbrake = new CarInfoItem();
    ICarInfoItem itemWaterTemp = new CarInfoItem();
    ICarInfoItem itemTrip = new CarInfoItem();
    ICarInfoItem itemRotation = new CarInfoItem();
    ICarInfoItem itemAvailableTrip = new CarInfoItem();

    private void initCarInfo(){
        itemSpeed.setTitle(getStr(R.string.UnitSpeed));
        itemSpeed.setValue("0km/h");
        if (!myCarInfoList.contains(itemSpeed)) {
            myCarInfoList.add(itemSpeed);
        }
        itemSafetyBelt.setTitle(getStr(R.string.car_belt));
        itemSafetyBelt.setValue("--");
        if (!myCarInfoList.contains(itemSafetyBelt)) {
            myCarInfoList.add(itemSafetyBelt);
        }
        itemHandbrake.setTitle(getStr(R.string.rsw_handbrakev));
        itemHandbrake.setValue("--");
        if (!myCarInfoList.contains(itemHandbrake)) {
            myCarInfoList.add(itemHandbrake);
        }
        itemWaterTemp.setTitle(getStr(R.string.ODB_Watertemp));
        itemWaterTemp.setValue("-℃");
        if (!myCarInfoList.contains(itemWaterTemp)) {
            myCarInfoList.add(itemWaterTemp);
        }
        itemTrip.setTitle(getStr(R.string.raise_drive_trip));
        itemTrip.setValue("-km");
        if (!myCarInfoList.contains(itemTrip)) {
            myCarInfoList.add(itemTrip);
        }
        itemRotation.setTitle(getStr(R.string.HWN_Rotation));
        itemRotation.setValue("-rpm");
        if (!myCarInfoList.contains(itemRotation)) {
            myCarInfoList.add(itemRotation);
        }
        itemAvailableTrip.setTitle(getStr(R.string.lefttrip));
        itemAvailableTrip.setValue("-km");
        if (!myCarInfoList.contains(itemAvailableTrip)) {
            myCarInfoList.add(itemAvailableTrip);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    ICarInfoItem itemTotalRange = new CarInfoItem();
    ICarInfoItem itemHEVRemainingRange = new CarInfoItem();
    ICarInfoItem itemPureElectricRemainingRange = new CarInfoItem();
    ICarInfoItem itemFuelConsumption = new CarInfoItem();
    ICarInfoItem itemElectricityConsumption = new CarInfoItem();
    ICarInfoItem itemSOC = new CarInfoItem();
    ICarInfoItem itemCarStatus = new CarInfoItem();
    CarInfoItem itemDischargePower = new CarInfoItem();
    CarInfoItem itemDischargeCapacity = new CarInfoItem();
    private void init9105CarInfo(){
        itemTotalRange.setTitle(getStr(R.string.RangeTotalXuHang));
        itemTotalRange.setValue("--");
        if (!myCarInfoList.contains(itemTotalRange)) {
            myCarInfoList.add(itemTotalRange);
        }
        itemHEVRemainingRange.setTitle(getStr(R.string.HEV_remaining_range));
        itemHEVRemainingRange.setValue("--");
        if (!myCarInfoList.contains(itemHEVRemainingRange)) {
            myCarInfoList.add(itemHEVRemainingRange);
        }
        itemPureElectricRemainingRange.setTitle(getStr(R.string.pure_electric_remaining_range));
        itemPureElectricRemainingRange.setValue("--");
        if (!myCarInfoList.contains(itemPureElectricRemainingRange)) {
            myCarInfoList.add(itemPureElectricRemainingRange);
        }
        itemFuelConsumption.setTitle(getStr(R.string.fuel_per_100km));
        itemFuelConsumption.setValue("--");
        if (!myCarInfoList.contains(itemFuelConsumption)) {
            myCarInfoList.add(itemFuelConsumption);
        }
        itemElectricityConsumption.setTitle(getStr(R.string.electric_consumption_per_100_km));
        itemElectricityConsumption.setValue("--");
        if (!myCarInfoList.contains(itemElectricityConsumption)) {
            myCarInfoList.add(itemElectricityConsumption);
        }
        itemSOC.setTitle(getStr(R.string.state_of_charge));
        itemSOC.setValue("--");
        if (!myCarInfoList.contains(itemSOC)) {
            myCarInfoList.add(itemSOC);
        }
        itemCarStatus.setTitle(getStr(R.string.vehicle_status));
        itemCarStatus.setValue("--");
        if (!myCarInfoList.contains(itemCarStatus)) {
            myCarInfoList.add(itemCarStatus);
        }
        itemDischargePower.setTitle(getStr(R.string.discharge_power));
        itemDischargePower.setValue("--");
        if (!myCarInfoList.contains(itemDischargePower)) {
            myCarInfoList.add(itemDischargePower);
        }
        itemDischargeCapacity.setTitle(getStr(R.string.discharge_capacity));
        itemDischargeCapacity.setValue("--");
        if (!myCarInfoList.contains(itemDischargeCapacity)) {
            myCarInfoList.add(itemDischargeCapacity);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void readCarInfo(byte[] pData){
        if(pData[2] == 0x03){
            itemSpeed.setValue(Util.get2byteToInt(pData[4],pData[3])/100 +"km/h");
        }
        if(pData[2] == 0x04){
            itemTrip.setValue(Util.get3byteToInt(pData[5],pData[4],pData[3])+"km");
            itemAvailableTrip.setValue(Util.get2byteToInt(pData[7],pData[6])/10 +"km");
        }
        if(pData[2] == 0x06){
            String result = "";
            if(Util.getData(pData[3],5) == 0){
                result += getStr(R.string.driver_belt_unfasten);
            }
            if(Util.getData(pData[3],4) == 0){
                result += getStr(R.string.passenger_belt_unfasten);
            }
            if(Util.getData(pData[3],4,5) == 3){
                result = getStr(R.string.Normal);
            }
            itemSafetyBelt.setValue(result);

            if(Util.getData(pData[3],0) == 1){
                itemHandbrake.setValue(getStr(R.string.bnr_gs_hand_pull));
            }else{
                itemHandbrake.setValue(getStr(R.string.bnr_gs_hand_down));
            }
        }
        if(pData[2] == 0x09){
            itemWaterTemp.setValue(((pData[3]&0xFF) - 40)+"℃");
        }
        if(pData[2] == 0x0A){
            itemRotation.setValue(Util.get2byteToInt(pData[4],pData[3])/4 + "rpm");
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.str_brightness_control))) {
            itemBrightness.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.str_adjustment_contrast))) {
            itemAdjustment.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Satisfaction))) {
            itemSatisfaction.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))) {
            itemLanguageSet.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
            item_right_video.setItemIndex(which);
            mSharedPreferencesUtil.put("haval_right_vedio", which);
//            mHaveRightVedio = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);

            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("A8020101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("A8020100");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("A8020105");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("A8020106");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("A8020107");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("A8020108");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("A8020109");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("A802010A");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("A802010B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("A802010C");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("A802010D");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("A802010F");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("A8020301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("A8020300");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("A8020303");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("A8020302");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("A8020305");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("A8020304");
                break;
            default:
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
    @Override
    public void deal360() {
        super.deal360();
        sendStringCmd("A70101");
        handle360Video(true);
    }
}
