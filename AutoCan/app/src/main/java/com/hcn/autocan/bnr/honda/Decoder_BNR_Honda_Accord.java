package com.hcn.autocan.bnr.honda;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.raise.Ford.Raise_FocusActiveParkFragment;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

/**
 * 比纳瑞 本田协议
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_BNR_Honda_Accord extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "bnr honda-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;

    private CanData_BNR_Honda mCanbusData;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_up,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat
    };

    int[] VISIBLE_ID = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down
    };

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_radio, R.string.main_radio},
    };

    public Decoder_BNR_Honda_Accord(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_Honda();
        }

        initRadio();
        initSetting();
        initLightSetting();

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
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

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.raise_hd_stand_mode);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
                        lp.topMargin = 100;
                        btn_temp.setLayoutParams(lp);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.raise_hd_gj_mode);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.raise_hd_fs_mode);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);

                        btn_temp = null;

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

    @Override
    public void RequestData() {
		sendStringCmd("810101");
        sendStringCmd("90022100");
        sendStringCmd("90023000");
        sendStringCmd("90023200");
        sendStringCmd("90023301");
        sendStringCmd("90023302");
        sendStringCmd("9002D101");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_Honda();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] air_rear_arr = null;
    private byte[] rightVArr = null;
    private int flag_rear = 0;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                //后座空调数据有变化时  显示后座空调信息 否则显示前座空调信息
//			if(Util.get3byteToInt(pData[8], pData[9], pData[10])!=flag_rear)
//			{
//				Log.i(TAG, "rear air");
//				ReadAirInfo_Rear(pData, size);
//			}else
//			{
                Log.i(TAG, "front air");
                ReadAirInfo(pData, size);
//			}

                flag_rear = Util.get3byteToInt(pData[8], pData[9], pData[10]);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
            case 0x23:
                if (mCanbusData.getRightVideo() == 1)
                    return false;

                ReadRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x33:
                ReadOilInfo(pData, size);
                break;
            case (byte) 0x30:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x32:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0x70: // 低配不带右视
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HONDA_ACCORD_RV) {

                    if (right_v > 100000) {
                        right_v = 0;
                    }
                    if (Util.getData(pData[3], 6, 6) == 1) {
                        key_press = true;
                        return false;
                    } else {
                        if (key_press) { //抬起动作
                            key_press = false;
                            right_v = right_v + 1;
                        }
                    }

                    if (Util.getData(pData[3], 7, 7) == 1 || right_v % 2 == 1) {
                        mCanbusData.setRightVideo(1);
                    } else {
                        mCanbusData.setRightVideo(0);

                    }

                    ReadRightVideo(pData, size);
                }
                break;
            case (byte) 0xD3:
                ReadLightInfo(pData, size);
                break;
            case (byte) 0xD1:
                ReadRadioInfo(pData,size);
                break;
        }

        return false;
    }

    //原车收音
    RadioData mRadioData;

    @Override
    public RadioData getRadioData() {
        return mRadioData;

    }

    private void initRadio() {
        mRadioData = new RadioData();
        //频点显示
        mRadioData.setItem_tv_freq(new RadioItem());
        mRadioData.getItem_tv_freq().setVisible(true);
        //波段显示
        mRadioData.setItem_tv_type(new RadioItem());
        mRadioData.getItem_tv_type().setVisible(true);
        //单位显示
        mRadioData.setItem_tv_unit(new RadioItem());
        mRadioData.getItem_tv_unit().setVisible(true);
        //预存台 设置12个并显示
        mRadioData.setNum_preset(12);
        ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
        for (int index = 0; index < mRadioData.getNum_preset(); index++) {
            I_Radio_Item item = new RadioItem();
            item.setVisible(true);
            list_pre_item.add(item);
        }
        mRadioData.setList_preset_item(list_pre_item);
        //临时文本显示
        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(true);

        mRadioData.setItem_status_scan(new RadioItem());
        mRadioData.getItem_status_scan().setVisible(true);

        mRadioData.setItem_status_stereo(new RadioItem());
        mRadioData.getItem_status_stereo().setVisible(true);

        mRadioData.setItem_status_ps(new RadioItem());
        mRadioData.getItem_status_ps().setVisible(true);

        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(true);
    }

    private int scaneStatus = 0;
    private void ReadRadioInfo(byte[] pData, int size){
        int value = Util.get2byteToInt(pData[5], pData[4]);
        String radioValue;
        if(pData[3] == 0x00){ //FM
            mRadioData.getItem_tv_type().setText("FM");
            radioValue = (value / 10.0f) + "";
            mRadioData.getItem_tv_freq().setText((value / 10.0f) + "");
            mRadioData.getItem_tv_unit().setText("MHz");
        }else {//AM
            mRadioData.getItem_tv_type().setText("AM");
            radioValue = value  + "";
            mRadioData.getItem_tv_freq().setText(value + "");
            mRadioData.getItem_tv_unit().setText("KHz");
        }

        if(Util.getData(pData[6],7) == 1){
            mRadioData.getItem_status_stereo().setVisible(true);
            mRadioData.getItem_status_stereo().setChecked(true);
        }else {
            mRadioData.getItem_status_stereo().setChecked(false);
        }

        scaneStatus = Util.getData(pData[6],6);
        if (scaneStatus == 1) {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
        } else {
            mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
        }

        for (int i = 0; i < mRadioData.getList_preset_item().size(); i++) {
            mRadioData.getList_preset_item().get(i).setChecked(false);
            mRadioData.getList_preset_item().get(i).setBackground(R.drawable.radio_preset_n);
        }

        int position = Util.getData(pData[6],0,3);
        if( pData[2] == 0x02 || pData[2] == 0x03){
            if(position < mRadioData.getNum_preset()) {
                writePresetValue(position, radioValue);
            }
        }
        if( pData[2] == 0x01 ){
            if( position != 0x00){
                position = position - 1;
                mRadioData.getList_preset_item().get(position).setChecked(true);
                mRadioData.getList_preset_item().get(position).setBackground(R.drawable.radio_preset_p);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    I_Radio_Item item_temp = null;
    private void writePresetValue(int position, String value) {
        item_temp = mRadioData.getList_preset_item().get(position);
        item_temp.setText(value + "");
        item_temp.setChecked(false);
        item_temp.setBackground(R.drawable.radio_preset_n);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadLightInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[2] >= 0 & pData[2] < 3) {
            item_screen.setItemIndex(pData[2]);
        }

        item_accord9_light.setShowValue("" + (pData[3] - 5));
        item_contrast.setShowValue("" + (pData[4] - 5));
        item_saturation.setShowValue("" + (pData[5] - 5));

        initLightSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }


    /**
     * @param pData
     * @param size
     */
    private void ReadOilInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        //索引1 车身各种油耗及里程信息
        if (pData[2] == 1) {
            mCanbusData.setInstant_oil(Util.get1byteToShort(pData[3]));
            if (Util.get2byteToInt(pData[4], pData[5]) == 0 ||
                    Util.get2byteToInt(pData[4], pData[5]) == 0xffff) {
                mCanbusData.setIntstant_avg_oil(0);
            } else {
                mCanbusData.setIntstant_avg_oil(Util.floatCutOne(Util.get2byteToInt(pData[4], pData[5]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[6], pData[7]) == 0
                    || Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
                mCanbusData.setHistory_avg_oil(0);
            } else {
                mCanbusData.setHistory_avg_oil(Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
            }
            if (Util.get2byteToInt(pData[8], pData[9]) == 0 ||
                    Util.get2byteToInt(pData[8], pData[9]) == 0xffff) {
                mCanbusData.setAvg_oil(0);
            } else {
                mCanbusData.setAvg_oil(Util.floatCutOne(Util.get2byteToInt(pData[8], pData[9]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0 ||
                    Util.get3byteToInt(pData[10], pData[11], pData[12]) == 0xffffff) {
                mCanbusData.setTrip_A(0);
            } else {
                mCanbusData.setTrip_A(Util.floatCutOne(Util.get3byteToInt(pData[10], pData[11], pData[12]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[13], pData[14]) == 0 ||
                    Util.get2byteToInt(pData[13], pData[14]) == 0xffff) {
                mCanbusData.setEndurance_dis(0);
            } else {
                mCanbusData.setEndurance_dis(Util.get2byteToInt(pData[13], pData[14]));
            }

            mCanbusData.setUnit_instant(Util.getData(pData[15], 0, 1));
            mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[15], 2, 3));
            mCanbusData.setUnit_avg_oil(Util.getData(pData[15], 4, 5));
            mCanbusData.setUnit_tripA(Util.getData(pData[15], 6, 6));
            mCanbusData.setUnit_endu_dis(Util.getData(pData[15], 7, 7));
            mCanbusData.setRange(Util.get1byteToShort(pData[16]));

        }// 索引2 TRIPA的记录信息
        else if (pData[2] == 2) {
            if (Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0x00 ||
                    Util.get3byteToInt(pData[3], pData[4], pData[5]) == 0xffffff) {
                mCanbusData.setOilA_one(0);
            } else {
                mCanbusData.setTripA_one(Util.floatCutOne(Util.get3byteToInt(pData[3], pData[4], pData[5]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[6], pData[7]) == 0x00 ||
                    Util.get2byteToInt(pData[6], pData[7]) == 0xffff) {
                mCanbusData.setOilA_one(0);
            } else {
                mCanbusData.setOilA_one(Util.floatCutOne(Util.get2byteToInt(pData[6], pData[7]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0x00
                    || Util.get3byteToInt(pData[8], pData[9], pData[10]) == 0xffffff) {
                mCanbusData.setTripA_two(0);
            } else {
                mCanbusData.setTripA_two(Util.floatCutOne(Util.get3byteToInt(pData[8], pData[9], pData[10]) * 0.1f));
            }
            if (Util.get2byteToInt(pData[11], pData[12]) == 0 ||
                    Util.get2byteToInt(pData[11], pData[12]) == 0xffff) {
                mCanbusData.setOilA_two(0);
            } else {
                mCanbusData.setOilA_two(Util.floatCutOne(Util.get2byteToInt(pData[11], pData[12]) * 0.1f));
            }

            if (Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0 ||
                    Util.get3byteToInt(pData[13], pData[14], pData[15]) == 0xffffff) {
                mCanbusData.setTripA_three(0);
            } else {
                mCanbusData.setTripA_three(Util.floatCutOne(Util.get3byteToInt(pData[13], pData[14], pData[15]) * 0.1f));
            }

            if (Util.get2byteToInt(pData[16], pData[17]) == 0 ||
                    Util.get2byteToInt(pData[16], pData[17]) == 0xffff) {
                mCanbusData.setOilA_three(0);
            } else {
                mCanbusData.setOilA_three(Util.floatCutOne(Util.get2byteToInt(pData[16], pData[17]) * 0.1f));
            }


            mCanbusData.setUnit_instant(Util.getData(pData[18], 0, 1));
            mCanbusData.setUnit_inst_avg_oil(Util.getData(pData[18], 2, 3));
            mCanbusData.setUnit_avg_oil(Util.getData(pData[18], 4, 5));
            mCanbusData.setUnit_tripA(Util.getData(pData[18], 6, 6));
            mCanbusData.setUnit_endu_dis(Util.getData(pData[18], 7, 7));
            mCanbusData.setRange(Util.get1byteToShort(pData[19]));
        }
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (Util.getData(pData[2], 0, 3) >= 0 & Util.getData(pData[2], 0, 3) <= 6) {
            item_Adjust_outside_temp.setItemIndex(Util.getData(pData[2], 0, 3));
        }
        item_tripA_reset_timing.setItemIndex(Util.getData(pData[2], 4, 5));
        item_tripB_reset_timing.setItemIndex(Util.getData(pData[2], 6, 7));
        item_interior_light_dim_time.setItemIndex(Util.getData(pData[3], 0, 1));
        item_headlight_auto_off_time.setItemIndex(Util.getData(pData[3], 2, 3));
        item_auto_light_sensitivity.setItemIndex(Util.getData(pData[3], 4, 6));
        if (Util.getData(pData[4], 0, 1) >= 0 & Util.getData(pData[4], 0, 1) <= 2) {
            item_door_auto_lock.setItemIndex(Util.getData(pData[4], 0, 1));
        }
        item_door_auto_unlock.setItemIndex(Util.getData(pData[4], 2, 3));
        item_security_relock_timer.setItemIndex(Util.getData(pData[4], 4, 5));
        item_key_remote_unlock.setItemIndex(Util.getData(pData[4], 6, 6));
        item_keyless_lock_answer_back.setItemIndex(Util.getData(pData[4], 7, 7));
        item_keyless_access_beep.setItemIndex(Util.getData(pData[5], 6, 6));
        if (Util.getData(pData[6], 6, 7) >= 0 & Util.getData(pData[6], 6, 7) <= 2) {
            item_adjust_alarm_volume.setItemIndex(Util.getData(pData[6], 6, 7));
        }
        item_save_mode_bg_light.setItemIndex(Util.getData(pData[6], 5, 5));
        item_speed_unit.setItemIndex(Util.getData(pData[6], 3, 3));
        item_tachometer.setItemIndex(Util.getData(pData[6], 2, 2));
        //	ISettingItem item_reset_maintenan =new SettingItem();
        //	ISettingItem item_default_all =new SettingItem();
        //ISettingItem item_deflation_warning_sys=new SettingItem();
        item_voice_alarm_volume.setItemIndex(Util.getData(pData[7], 7, 7));
        item_power_save_mode_boot_stop.setItemIndex(Util.getData(pData[7], 6, 6));
        item_front_car_tips_sound.setItemIndex(Util.getData(pData[7], 5, 5));
        item_stop_lkas_sound.setItemIndex(Util.getData(pData[7], 4, 4));
        item_front_warning_distance.setItemIndex(Util.getData(pData[7], 2, 3));
        item_lane_departure_warning_sys.setItemIndex(Util.getData(pData[7], 0, 1));

        item_speed_meter.setItemIndex(Util.getData(pData[8], 7, 7));
        Log.i(TAG, "trafic " + Util.getData(pData[8], 2, 2));
        item_traffic_icon.setItemIndex(Util.getData(pData[8], 1, 1));
        item_smart_tips.setItemIndex(Util.getData(pData[8], 0, 0));
        //ISettingItem item_launguage_mode=new SettingItem();

        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
    }


    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车门数据有变化才刷新
    int old_door_data;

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
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);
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

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 4);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 4);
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



    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        //		air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        air_obj.Sync(Util.getData(pData[2], 4, 4));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.frontDisFog(Util.getData(pData[6], 7, 7));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[5], 7, 7) == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }
		if(Util.isPort()){
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show && Util.getData(pData[3], 4, 4) == 1) {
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
        air_obj.autoMode(Util.getData(pData[10], 7, 7));
        air_obj.windMode(dealWindMode(Util.getData(pData[9], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[9], 0, 3));
        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[5], 7, 7) == 1) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[8] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[8]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }
        air_obj.setRightTemp("REAR");

        if ((air_obj.getPowerFlag() == 1
                || air_obj.getWind_level() > 0)
                && CanApp.air_show && Util.getData(pData[9], 4, 4) == 1) {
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
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x09:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		/*case 0x17:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
			break;*/
            //yuhaifeng 修改小屏幕跳转的时候，会切到菜单界面
		case 0x30:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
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

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        if (mCanbusData.getRightVideo() == 1) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
            return;
        }

        int eps = 0;
        int direction = 0;
        eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

        if (Util.getData(dataH, 7, 7) == 1) {
            direction = 1;
            eps = (65535 - eps);
            eps = eps / 100;
        } else {
            direction = -1;
            eps = eps / 100;
        }
        eps = (int) ((eps / 46f) * 54);
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START||
                Util.isForegroundWithFullName(mServiceContext,"ivicar.cn.ivicaravm.MainActivity")) {
            sendStringCmd("90022900");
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte mediaArr[] = new byte[0x0A];
        mediaArr[0] = (byte) 0xC0;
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

        byte[] title_arr = new byte[36];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0xCB;
        title_arr[1] = (byte) 34;
        title_arr[2] = 0x02;
        title_arr[3] = 0x02;
        sendSrcCmdByCharSet(title_arr, mTitle, 4, "UTF-16LE");
        title_arr = null;

        byte[] mAlbumArr = new byte[36];
        for (int index = 0; index < mAlbumArr.length; index++) {
            mAlbumArr[index] = (byte) 0x00;
        }
        mAlbumArr[0] = (byte) 0xCB;
        mAlbumArr[1] = (byte) 34;
        mAlbumArr[2] = 0x03;
        mAlbumArr[3] = 0x02;
        sendSrcCmdByCharSet(mAlbumArr, mAlbum, 4, "UTF-16LE");
        mAlbumArr = null;

        byte[] mArtistArr = new byte[36];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0xCB;
        mArtistArr[1] = (byte) 34;
        mArtistArr[2] = 0x04;
        mArtistArr[3] = 0x02;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 4, "UTF-16LE");
        mArtistArr = null;
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        Log.i(TAG, "BTinfo2.bt_signal " + BTinfo2.bt_signal);
        Log.i(TAG, "BTinfo2.bt_battery " + BTinfo2.bt_battery);
        byte btStatusArr[] = new byte[4];
        btStatusArr[0] = (byte) 0xC5;
        btStatusArr[1] = 0x02;
        btStatusArr[2] = (byte) (BTinfo2.bt_signal << 4 | BTinfo2.bt_battery);
        int btStatus = 0;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            btStatus = 2;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            btStatus = 4;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            btStatus = 1;
        }

        // 0 disconnect //1 connecting //2 disconnecting //3 connected
        int btConn = 0;
        if (BTinfo.state == 0) {
            btConn = 0;
        } else if (BTinfo.state == 1) {
        } else if (BTinfo.state == 3) {
            btConn = 1;
        }

        btStatusArr[3] = (byte) (btConn << 4 | btStatus);
        sendCmdToCan(btStatusArr, btStatusArr.length);

        String btNum = "" + BTinfo.mBTCALLNumber;
        byte[] btinfo_arr = new byte[36];
        for (int index = 0; index < btinfo_arr.length; index++) {
            btinfo_arr[index] = 0x46;  //ASSIIC F
        }
        btinfo_arr[0] = (byte) 0xCB;
        btinfo_arr[1] = (byte) 34;
        btinfo_arr[2] = (byte) 0x01;
        btinfo_arr[3] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        btNum = btNum.replace(" ", "");
        sendSrcCmd(btinfo_arr, btNum, 4);
        btinfo_arr = null;

        byte[] btName_arr = new byte[36];
        String btName = BTinfo.mBTCALLUser;
        for (int index = 0; index < btName_arr.length; index++) {
            btName_arr[index] = 0x00;  //ASSIIC F
        }
        btName_arr[0] = (byte) 0xCB;
        btName_arr[1] = (byte) 34;
        btName_arr[2] = (byte) 0x05;
        btName_arr[3] = (byte) 0x02;
        Log.i(TAG, "bt mBTCALLUser " + BTinfo.mBTCALLUser);
        sendSrcCmdByCharSet(btName_arr, btName, 4, "UTF-16LE");
        btName_arr = null;
    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            Log.i(TAG, "cmd str " + cmd);

            try {
                tem = new byte[cmd.getBytes("ISO-8859-1").length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes("ISO-8859-1");
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }

            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, "send err " + e.getMessage());
        }

    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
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
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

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
                //sendStringCmd("820101");
                //sendStringCmd("C0020101");
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                //	sendStringCmd("820104");
                //sendStringCmd("C0020813");
                break;
            case AppMode.AUX:
                //sendStringCmd("820103");
                sendStringCmd("C0020730");
                break;
            case AppMode.BTA2DP:
                //sendStringCmd("820106");
                sendStringCmd("C0020B40");
                break;
        }
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            sendStringCmd("C0020000");
        }
    }

    @Override
    public boolean RadioInfo() {

        byte radioArr[] = new byte[0x0A];
        radioArr[0] = (byte) 0xC0;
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
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        byte volumeArr[] = new byte[3];
        volumeArr[0] = (byte) 0xC4;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) vol;
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0x84;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }

                break;

            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x22;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x22;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x23;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x23;
                    cmdByte[3] = 0x01;
                }
                break;

//		case R.id.air_set_fornt_heat:
//			if(event.getAction()==MotionEvent.ACTION_UP)
//			{
//			  cmdByte[2]=0x05;
//				cmdByte[3]=0x00;
//			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
//			{
//				  cmdByte[2]=0x05;
//					cmdByte[3]=0x01;
//				}
//			break;
//		case R.id.air_set_back_heat:
//			if(event.getAction()==MotionEvent.ACTION_UP)
//			{
//			  cmdByte[2]=0x06;
//				cmdByte[3]=0x00;
//			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
//			{
//				  cmdByte[2]=0x06;
//					cmdByte[3]=0x01;
//				}
//			break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x18;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x18;
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1C;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1D;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1F;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1F;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1B;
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
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
			sendStringCmd("90023301");
			try {
				Thread.sleep(50);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			sendStringCmd("90023302");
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

        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            time = null;
            return;
        }

        byte[] srcCmd = new byte[4];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x89;
        srcCmd[1] = (byte) 0x02;
        srcCmd[2] = (byte) (timeFormat << 7 | time.hour);
        srcCmd[3] = (byte) time.minute;
        //   srcCmd[5]=(byte) time.second;
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    //默认凌派
    ISettingItem item_Adjust_outside_temp = new SettingItem();
    ISettingItem item_tripA_reset_timing = new SettingItem();
    ISettingItem item_tripB_reset_timing = new SettingItem();

    ISettingItem item_interior_light_dim_time = new SettingItem();
    ISettingItem item_headlight_auto_off_time = new SettingItem();

    //16思域/17CRV/10雅阁 0x06
    ISettingItem item_auto_light_sensitivity = new SettingItem();

    ISettingItem item_door_auto_lock = new SettingItem();
    ISettingItem item_door_auto_unlock = new SettingItem();
    ISettingItem item_key_remote_unlock = new SettingItem();
    ISettingItem item_keyless_lock_answer_back = new SettingItem();

    ISettingItem item_security_relock_timer = new SettingItem();
    ISettingItem item_keyless_access_beep = new SettingItem();
    //keyless access beep volume 九代雅阁
    //remote start system

    //Keyless access light flash(
    //Auto interior  illumination sensitivity(


    //new message notification 16思域 /17CRV

    //16思域/17CRV/10雅阁
    //walk away auto lock
    //remote start system on/off
    //eyless acess light flash
    //auto interior illumintation sensitivity
    //auto head light on with wiper on
    //驾驶员注意力监测器

    //16思域 17CRV
    //遥控开启条件设定
    //使用外手柄电动打开

    //Door unlock mode  ALL

    //16思域 17CRV
    //0x25
    //0x26

    //17CRV
    //0x28
    //驾驶员注意力监视器
    //0x2A
    //0x2B


    ISettingItem item_reset_maintenan = new SettingItem();
    ISettingItem item_default_all = new SettingItem();
    ISettingItem item_deflation_warning_sys = new SettingItem();
    ISettingItem item_adjust_alarm_volume = new SettingItem();
    ISettingItem item_save_mode_bg_light = new SettingItem();
    ISettingItem item_speed_unit = new SettingItem();
    ISettingItem item_tachometer = new SettingItem();

    ISettingItem item_power_save_mode_boot_stop = new SettingItem();
    ISettingItem item_voice_alarm_volume = new SettingItem();
    ISettingItem item_front_warning_distance = new SettingItem();
    ISettingItem item_front_car_tips_sound = new SettingItem();
    ISettingItem item_stop_lkas_sound = new SettingItem();
    ISettingItem item_lane_departure_warning_sys = new SettingItem();
    ISettingItem item_speed_meter = new SettingItem();
    ISettingItem item_traffic_icon = new SettingItem();
    ISettingItem item_launguage_mode = new SettingItem();
    ISettingItem item_back_c_voice = new SettingItem();
    ISettingItem item_smart_tips = new SettingItem();


    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    String Adjust_outside_temp[][] =
            {{"-3", "-2", "-3", "0", "1", "2", "3"}
                    , {"C603000000", "C603000100", "C603000200", "C603000300"
                    , "C603000400", "C603000500", "C603000600"}};

    String tripA_reset_timing[][] =
            {{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
                    , getStr(R.string.raise_hd_manually)}
                    , {"C603020000", "C603020100", "C603020200"}};

    String tripB_reset_timing[][] =
            {{getStr(R.string.raise_hd_refuel), getStr(R.string.raise_hd_ignite_off)
                    , getStr(R.string.raise_hd_manually)}
                    , {"C603030000", "C603030100", "C603030200"}};

    String auto_light_sensitivity[][] =
            {{getStr(R.string.raise_hd_min), getStr(R.string.raise_hd_low)
                    , getStr(R.string.raise_hd_mid), getStr(R.string.raise_hd_high)
                    , getStr(R.string.raise_hd_max)}
                    , {"C603060000", "C603060100", "C603060200", "C603060300", "C603060400"}};

    String interior_light_dim_time[][] =
            {{"15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
                    , "60" + getStr(R.string.hw_time_unit_sec)}
                    , {"C603040000", "C603040100", "C603040200"}};

    String headlight_auto_off_time[][] = {{"0" + getStr(R.string.hw_time_unit_sec), "15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec)
            , "60" + getStr(R.string.hw_time_unit_sec)}
            , {"C603050000", "C603050100", "C603050200", "C603050300"}};

    String door_auto_lock[][] =
            {{getStr(R.string.raise_hd_veh_speed), getStr(R.string.raise_hd_shit), getStr(R.string.hw_gm_close)}
                    , {"C603070000", "C603070100", "C603070200"}};

    String door_auto_unlock[][] =
            {{getStr(R.string.raise_hd_driver_door_open), getStr(R.string.raise_hd_all_door_to_p), getStr(R.string.raise_hd_ig_off), getStr(R.string.hw_gm_close)}
                    , {"C603080000", "C603080100", "C603080200", "C603080300"}};

    String key_remote_unlock[][] =
            {{getStr(R.string.hw_gm_driver_door), getStr(R.string.hw_gm_all_door)}
                    , {"C603090000", "C603090100"}};

    String keyless_lock_answer_back[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6030A0000", "C6030A0100"}};

    String security_relock_timer[][] = {{"30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec)
            , "90" + getStr(R.string.hw_time_unit_sec)}
            , {"C6030B0000", "C6030B0100", "C6030B0200"}};

    String keyless_access_beep[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6030D0000", "C6030D0100"}};

    String reset_maintenan[][] =
            {{""}
                    , {"C6030E0000"}};

    String default_all[][] =
            {{""}
                    , {"C6030F0000"}};

    String deflation_warning_sys[][] =
            {{""}
                    , {"C603110000"}};

    String adjust_alarm_volume[][] =
            {{getStr(R.string.hw_gm_high), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_low)}
                    , {"C603120000", "C603120100", "C603120200"}};

    String save_mode_bg_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603130000", "C603130100"}};

    String speed_unit[][] =
            {{"km/h", "mph"}
                    , {"C603150000", "C603150100"}};

    String tachometer[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603160000", "C603160100"}};

    String power_save_mode_boot_stop[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6031D0000", "C6031D0100"}};

    String voice_alarm_volume[][] =
            {{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"C6031E0000", "C6031E0100"}};

    String front_warning_distance[][] =
            {{getStr(R.string.raise_hd_far), getStr(R.string.raise_hd_mid), getStr(R.string.raise_hd_near)}
                    , {"C6031F0000", "C6031F0100", "C6031F0200"}};

    String front_car_tips_sound[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603200000", "C603200100"}};
    String stop_lkas_sound[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603210000", "C603210100"}};
    String lane_departure_warning_sys[][] =
            {{getStr(R.string.hw_gm_mid), getStr(R.string.raise_hd_wide), getStr(R.string.raise_hd_warning)}
                    , {"C603220000", "C603220100", "C603220200"}};
    String speed_meter[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603230000", "C603230100"}};
    String traffic_icon[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603E00000", "C603E00100"}};

    String smart_tips[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C603E10000", "C603E10100"}};

    String launguage_mode[][] =
            {{getStr(R.string.raise_hd_ch), getStr(R.string.raise_hd_eng)}
                    , {"C603550000", "C603550100"}};

    String back_c_voice[][] =
            {{getStr(R.string.hw_gm_open), getStr(R.string.hw_gm_close)}
                    , {"C603550000", "C603550100"}};

    private void initSetting() {
        item_Adjust_outside_temp.setItemTitle(getStr(R.string.raise_hd_Adjust_outside_temp));
        item_Adjust_outside_temp.setItemDialogStr(Adjust_outside_temp);

        item_tripA_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripA_reset_timing));
        item_tripA_reset_timing.setItemDialogStr(tripA_reset_timing);

        item_tripB_reset_timing.setItemTitle(getStr(R.string.raise_hd_tripB_reset_timing));
        item_tripB_reset_timing.setItemDialogStr(tripB_reset_timing);

        item_auto_light_sensitivity.setItemTitle(getStr(R.string.raise_hd_auto_light_sensitivity));
        item_auto_light_sensitivity.setItemDialogStr(auto_light_sensitivity);

        item_interior_light_dim_time.setItemTitle(getStr(R.string.raise_hd_interior_light_dim_time));
        item_interior_light_dim_time.setItemDialogStr(interior_light_dim_time);

        item_headlight_auto_off_time.setItemTitle(getStr(R.string.raise_hd_headlight_auto_off_time));
        item_headlight_auto_off_time.setItemDialogStr(headlight_auto_off_time);

        item_door_auto_lock.setItemTitle(getStr(R.string.raise_hd_door_auto_lock));
        item_door_auto_lock.setItemDialogStr(door_auto_lock);

        item_door_auto_unlock.setItemTitle(getStr(R.string.raise_hd_auto_door_unlock));
        item_door_auto_unlock.setItemDialogStr(door_auto_unlock);


        item_key_remote_unlock.setItemTitle(getStr(R.string.raise_hd_key_remote_unlock));
        item_key_remote_unlock.setItemDialogStr(key_remote_unlock);

        item_keyless_lock_answer_back.setItemTitle(getStr(R.string.raise_hd_keyless_lock_answer_back));
        item_keyless_lock_answer_back.setItemDialogStr(keyless_lock_answer_back);

        item_security_relock_timer.setItemTitle(getStr(R.string.raise_hd_security_relock_timer));
        item_security_relock_timer.setItemDialogStr(security_relock_timer);

        item_keyless_access_beep.setItemTitle(getStr(R.string.raise_hd_keyless_access_beep));
        item_keyless_access_beep.setItemDialogStr(keyless_access_beep);

        item_reset_maintenan.setItemTitle(getStr(R.string.raise_hd_reset_maintenan));
        item_reset_maintenan.setItemDialogStr(reset_maintenan);
        item_reset_maintenan.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_default_all.setItemTitle(getStr(R.string.raise_hd_default_all));
        item_default_all.setItemDialogStr(default_all);
        item_default_all.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_deflation_warning_sys.setItemTitle(getStr(R.string.raise_hd_deflation_warning_sys));
        item_deflation_warning_sys.setItemDialogStr(deflation_warning_sys);
        item_deflation_warning_sys.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_adjust_alarm_volume.setItemTitle(getStr(R.string.raise_hd_adjust_alarm_volume));
        item_adjust_alarm_volume.setItemDialogStr(adjust_alarm_volume);

        item_save_mode_bg_light.setItemTitle(getStr(R.string.raise_hd_save_mode_bg_light));
        item_save_mode_bg_light.setItemDialogStr(save_mode_bg_light);

        item_speed_unit.setItemTitle(getStr(R.string.raise_hd_speed_unit));
        item_speed_unit.setItemDialogStr(speed_unit);

        item_tachometer.setItemTitle(getStr(R.string.raise_hd_tachometer));
        item_tachometer.setItemDialogStr(tachometer);

        item_power_save_mode_boot_stop.setItemTitle(getStr(R.string.raise_hd_power_save_mode_boot_stop));
        item_power_save_mode_boot_stop.setItemDialogStr(power_save_mode_boot_stop);

        item_voice_alarm_volume.setItemTitle(getStr(R.string.raise_hd_voice_alarm_volume));
        item_voice_alarm_volume.setItemDialogStr(voice_alarm_volume);

        item_front_warning_distance.setItemTitle(getStr(R.string.raise_hd_front_warning_distance));
        item_front_warning_distance.setItemDialogStr(front_warning_distance);

        item_front_car_tips_sound.setItemTitle(getStr(R.string.raise_hd_acc_front_car_tips_sound));
        item_front_car_tips_sound.setItemDialogStr(front_car_tips_sound);

        item_stop_lkas_sound.setItemTitle(getStr(R.string.raise_hd_stop_lkas_sound));
        item_stop_lkas_sound.setItemDialogStr(stop_lkas_sound);

        item_lane_departure_warning_sys.setItemTitle(getStr(R.string.raise_hd_lane_departure_warning_sys));
        item_lane_departure_warning_sys.setItemDialogStr(lane_departure_warning_sys);

        item_speed_meter.setItemTitle(getStr(R.string.raise_hd_speed_meter));
        item_speed_meter.setItemDialogStr(speed_meter);

        item_traffic_icon.setItemTitle(getStr(R.string.raise_hd_traffic_icon));
        item_traffic_icon.setItemDialogStr(traffic_icon);

        item_smart_tips.setItemTitle(getStr(R.string.raise_hd_smart_tips));
        item_smart_tips.setItemDialogStr(smart_tips);


        item_launguage_mode.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
        item_launguage_mode.setItemDialogStr(launguage_mode);


        settingList.clear();
        settingList = addToSettingItem(settingList, item_Adjust_outside_temp);
        settingList = addToSettingItem(settingList, item_tripA_reset_timing);
        settingList = addToSettingItem(settingList, item_tripB_reset_timing);
        settingList = addToSettingItem(settingList, item_interior_light_dim_time);
        settingList = addToSettingItem(settingList, item_headlight_auto_off_time);
        settingList = addToSettingItem(settingList, item_auto_light_sensitivity);
        settingList = addToSettingItem(settingList, item_door_auto_lock);
        settingList = addToSettingItem(settingList, item_door_auto_unlock);
        settingList = addToSettingItem(settingList, item_key_remote_unlock);
        settingList = addToSettingItem(settingList, item_keyless_lock_answer_back);
        settingList = addToSettingItem(settingList, item_security_relock_timer);
        settingList = addToSettingItem(settingList, item_keyless_access_beep);
        settingList = addToSettingItem(settingList, item_reset_maintenan);
        settingList = addToSettingItem(settingList, item_default_all);
        settingList = addToSettingItem(settingList, item_deflation_warning_sys);
        //settingList=addToSettingItem(settingList, item_adjust_alarm_volume);
        //	settingList=addToSettingItem(settingList, item_save_mode_bg_light);
        //	settingList=addToSettingItem(settingList, item_speed_unit);
        //	settingList=addToSettingItem(settingList, item_tachometer);
        settingList = addToSettingItem(settingList, item_power_save_mode_boot_stop);
        settingList = addToSettingItem(settingList, item_voice_alarm_volume);
        settingList = addToSettingItem(settingList, item_front_warning_distance);
        settingList = addToSettingItem(settingList, item_front_car_tips_sound);
        settingList = addToSettingItem(settingList, item_stop_lkas_sound);
        settingList = addToSettingItem(settingList, item_lane_departure_warning_sys);
        //settingList=addToSettingItem(settingList, item_speed_meter);
        settingList = addToSettingItem(settingList, item_traffic_icon);
        settingList = addToSettingItem(settingList, item_smart_tips);

        //	settingList=addToSettingItem(settingList, item_launguage_mode);

        menuSetting.setMenuTitle(getStr(R.string.raise_hd_stand_set));
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    ArrayList<ISettingItem> settingLightList = new ArrayList<ISettingItem>();
    IMenuItem menuLightSetting = new MenuItem();

    ISettingItem item_accord9_light;
    ISettingItem item_contrast = new SettingItem();
    ISettingItem item_saturation = new SettingItem();
    ISettingItem item_screen = new SettingItem();
    Object light_obj[][] =
            {{R.string.golf_Minimum}
                    , {"000000"}};

    String screen_mode[][] =
            {{getStr(R.string.raise_hd_backlight_mode_nomal)
                    , getStr(R.string.raise_hd_backlight_mode_dim)
                    , getStr(R.string.raise_hd_backlight_mode_black)}
                    , {"C603420000", "C603420100", "C603420200"}};

    private void initLightSetting() {

        //
        if (item_accord9_light == null) {
            item_accord9_light = new SettingItem();

            item_accord9_light.setItemDialogObject(light_obj);
            item_accord9_light.setItemTitleRid(R.string.raise_hd_backlight_brightness);
            item_accord9_light.setItemTitle(getStr(R.string.raise_hd_backlight_brightness));
            item_accord9_light.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_accord9_light.setShowValue("0");

            item_contrast.setItemDialogObject(light_obj);
            item_contrast.setItemTitleRid(R.string.raise_hd_backlight_contrast);
            item_contrast.setItemTitle(getStr(R.string.raise_hd_backlight_contrast));
            item_contrast.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_contrast.setShowValue("0");

            item_saturation.setItemDialogObject(light_obj);
            item_saturation.setItemTitleRid(R.string.raise_hd_backlight_saturation);
            item_saturation.setItemTitle(getStr(R.string.raise_hd_backlight_saturation));
            item_saturation.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_saturation.setShowValue("0");

        }


        item_screen.setItemTitle(getStr(R.string.raise_hd_backlight_mode));
        item_screen.setItemDialogStr(screen_mode);


        settingLightList.clear();

        settingLightList = addToSettingItem(settingLightList, item_accord9_light);
        settingLightList = addToSettingItem(settingLightList, item_contrast);
        settingLightList = addToSettingItem(settingLightList, item_saturation);
        settingLightList = addToSettingItem(settingLightList, item_screen);


        menuLightSetting.setMenuTitle(getStr(R.string.raise_hd_light_set));
        menuLightSetting.setSettingItem(settingLightList);

        allMenu = addToMenu(allMenu, menuLightSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
            item_launguage_mode.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        Log.i(TAG, "title " + iSettingItem.getItemTitle());
        int showValue = 0;
        byte cmdArr[] = new byte[5];
        cmdArr[0] = (byte) 0xC6;
        cmdArr[1] = 0x03;
        cmdArr[2] = 0x00;
        cmdArr[3] = 0x00;
        cmdArr[4] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_brightness))) {
            Log.i(TAG, "light");
            showValue = Integer.parseInt(item_accord9_light.getShowValue());
            showValue = showValue - 1;
            if (showValue <= -5) {
                showValue = -5;
            }
            cmdArr[2] = 0x43;
            cmdArr[3] = (byte) (showValue + 5);
            item_accord9_light.setShowValue("" + showValue);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_contrast))) {
            Log.i(TAG, "contrast");
            showValue = Integer.parseInt(item_contrast.getShowValue());
            showValue = showValue - 1;
            if (showValue <= -5) {
                showValue = -5;
            }
            cmdArr[2] = 0x44;
            cmdArr[3] = (byte) (showValue + 5);

            item_contrast.setShowValue("" + showValue);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_saturation))) {
            Log.i(TAG, "item_saturation");
            showValue = Integer.parseInt(item_saturation.getShowValue());
            showValue = showValue - 1;
            if (showValue <= -5) {
                showValue = -5;
            }
            cmdArr[2] = 0x45;
            cmdArr[3] = (byte) (showValue + 5);

            item_saturation.setShowValue("" + showValue);
        }
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        int showValue = 0;
        byte cmdArr[] = new byte[5];
        cmdArr[0] = (byte) 0xC6;
        cmdArr[1] = 0x03;
        cmdArr[2] = 0x00;
        cmdArr[3] = 0x00;
        cmdArr[4] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_brightness))) {
            showValue = Integer.parseInt(item_accord9_light.getShowValue());
            showValue = showValue + 1;
            if (showValue >= 5) {
                showValue = 5;
            }
            cmdArr[2] = 0x43;
            cmdArr[3] = (byte) (showValue + 5);

            item_accord9_light.setShowValue("" + (showValue));
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_contrast))) {
            showValue = Integer.parseInt(item_contrast.getShowValue());
            showValue = showValue + 1;
            if (showValue >= 5) {
                showValue = 5;
            }
            cmdArr[2] = 0x44;
            cmdArr[3] = (byte) (showValue + 5);

            item_contrast.setShowValue("" + (showValue));
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_backlight_saturation))) {
            showValue = Integer.parseInt(item_saturation.getShowValue());
            showValue = showValue + 1;
            if (showValue >= 5) {
                showValue = 5;
            }
            cmdArr[2] = 0x45;
            cmdArr[3] = (byte) (showValue + 5);
            item_saturation.setShowValue("" + (showValue));
        }


        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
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
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub


        Log.i(TAG, "right video " + mCanbusData.getRightVideo());

        if (mCanbusData.getRightVideo() == 1) //打开右视
        {
            handleRightVideo(true);
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            byte cmdArr[] = new byte[0x05];
            for (int i = 0; i < cmdArr.length; i++) {
                cmdArr[i] = 0x00;
            }
            cmdArr[0] = (byte) 0xC6;
            cmdArr[1] = 0x03;
            cmdArr[2] = 0x40;
            cmdArr[3] = 0x00;
            cmdArr[4] = 0x00;
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                case R.id.crtl_360_front:    // 标准模式
                    cmdArr[3] = 0x00;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_rear://广角模式
                    cmdArr[3] = 0x01;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left: //俯角模式
                    cmdArr[3] = 0x02;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
//					case R.id.crtl_360_right:
//						sendStringCmd("83020A04");
//						break;
//					case R.id.crtl_360_vision_set:
//						sendStringCmd("83020A05");
//						break;

                case R.id.camera_close:
                    handle360Video(false);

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

    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    private boolean isClickType = false;
    @Override
    public void callBackOnRadioClick(View v) {

        isClickType = false;

        byte[] data = new byte[6];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = 0x00;
        data[4] = 0x00;
        switch (v.getId()){
            case R.id.btn_radio_seek_up:
                data[2] = 0x35;
                data[3] = 0x02;
                break;
            case R.id.btn_radio_seek_down:
                data[2] = 0x35;
                data[3] = 0x01;
                break;
            case R.id.btn_pre_set_1:
                data[2] = 0x37;
                data[3] = 0x00;
                break;
            case R.id.btn_pre_set_2:
                data[2] = 0x37;
                data[3] = 0x01;
                break;
            case R.id.btn_pre_set_3:
                data[2] = 0x37;
                data[3] = 0x02;
                break;
            case R.id.btn_pre_set_4:
                data[2] = 0x37;
                data[3] = 0x03;
                break;
            case R.id.btn_pre_set_5:
                data[2] = 0x37;
                data[3] = 0x04;
                break;
            case R.id.btn_pre_set_6:
                data[2] = 0x37;
                data[3] = 0x05;
                break;
            case R.id.btn_pre_set_7:
                data[2] = 0x37;
                data[3] = 0x06;
                break;
            case R.id.btn_pre_set_8:
                data[2] = 0x37;
                data[3] = 0x07;
                break;
            case R.id.btn_pre_set_9:
                data[2] = 0x37;
                data[3] = 0x08;
                break;
            case R.id.btn_pre_set_10:
                data[2] = 0x37;
                data[3] = 0x09;
                break;
            case R.id.btn_pre_set_11:
                data[2] = 0x37;
                data[3] = 0x10;
                break;
            case R.id.btn_pre_set_12:
                data[2] = 0x37;
                data[3] = 0x11;
                break;
            case R.id.btn_scan:
                if(scaneStatus == 1){
                    data[2] = 0x30;
                    data[3] = 0x03;
                }else {
                    data[2] = 0x30;
                    data[3] = 0x01;
                }
                break;
            case R.id.tv_type:
                if( mRadioData.getItem_tv_type().getText().equals("FM") ){
                    data[2] = 0x38;
                    data[3] = 0x02;
                }else {
                    data[2] = 0x38;
                    data[3] = 0x01;
                }
                isClickType = true;
                break;
        }
        sendCmdToCan(data, data.length);
        if(isClickType){
            sendStringCmd("9002D101");
        }
    }

    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_oil) {
            canActivity.switchFragment(OilFragment_BNR_Honda.class.getName());
        }else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(CanRadioFragment.class
                    .getName());
        }
    }
}
