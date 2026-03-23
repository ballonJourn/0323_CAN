package com.hcn.autocan.luzheng.lexusis;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.bnr.Toyota.FragmentCD_BNR_12CROWN;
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
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

public class LuzhengToyotaTacomaDecoder extends CanDataBaseDecorder {
    private String TAG="LuzhengToyotaTacomaDecoder_";
    private CanbusData_Raise_Toyota mCanbusData;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_ac_max,
            R.id.air_set_nanoe,
            R.id.air_set_auto_swing,
            R.id.air_set_steer,
            R.id.air_autoswing,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_wind_mode,
    };

    int[][] Menu = {
            { R.drawable.can_eq, R.string.main_careq },
            { R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo },
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_radio, R.string.main_radio},
            {R.drawable.can_cd, R.string.main_carcd},
    };

    private FrontRadarWindow mFrontRadarView;

    public LuzhengToyotaTacomaDecoder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mCanbusData = (CanbusData_Raise_Toyota) getCanbusData();
        initSetting();
        initRadio();
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity)
                    .switchFragment(Raise_ToyotaEQFragment.class
                            .getName());
        }else if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        //
        else if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity)
                    .switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            ((CanActivity) canActivity)
                    .switchFragment(FragmentCD_BNR_12CROWN.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(CanRadioFragment.class.getName());
        }else if(imageID==R.drawable.can_power_n){
            ((CanActivity) canActivity).switchFragment(Raise_ToyotaPowerFragment.class.getName());
        }
    }

    @Override
    public RadioData getRadioData() {
        return mRadioData;

    }

    private void ReadPowerInfo(byte[] pData, int size) {
        mCanbusData.mBattery = Util.getData(pData[2], 0, 3);
        mCanbusData.mMotorToBattery = Util.getData(pData[3], 0);
        mCanbusData.mMotorToWheel = Util.getData(pData[3], 1);
        mCanbusData.mEngineToMotor = Util.getData(pData[3], 2);
        mCanbusData.mEngineToWheel = Util.getData(pData[3], 3);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3], 4);
        mCanbusData.mWheelToMotor = Util.getData(pData[3], 5);
        NotifyUI(mCanbusData, pData[0]);
    }

    //radio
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

        mRadioData.setNum_preset(6);
        ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
        for (int index = 0; index < mRadioData.getNum_preset(); index++) {
            I_Radio_Item item = new RadioItem();
            item.setVisible(true);
            list_pre_item.add(item);
        }
        mRadioData.setList_preset_item(list_pre_item);

        mRadioData.setItem_status_rds(new RadioItem());
        mRadioData.getItem_status_rds().setVisible(true);

        mRadioData.setItem_status_scan(new RadioItem());
        mRadioData.getItem_status_scan().setVisible(true);

        mRadioData.setItem_status_stereo(new RadioItem());
        mRadioData.getItem_status_stereo().setVisible(true);

        mRadioData.setItem_status_ps(new RadioItem());
        mRadioData.getItem_status_ps().setVisible(true);

        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(true);
    }

    I_Radio_Item item_temp = null;

    private void dealPreset(int preset) {
        if (item_temp != null) {
            item_temp.setBackground(R.drawable.btn_preset);
            item_temp.setChecked(false);
        }
        if (preset > 0 && preset <= 6) {
            item_temp = mRadioData.getList_preset_item().get(preset - 1);
            // item_temp.setText(mRadioData.getItem_tv_freq().getText());
            item_temp.setChecked(true);
            item_temp.setBackground(R.drawable.radio_preset_p);
        }
    }

    private void readRadioPreset(byte[] pData) {
        int preStation = Util.getData(pData[2], 0, 2);
        for (int i = 1; i <= 6; i++) {
            writePresetValue(i, Util.get2byteToInt(pData[i * 2 + 1], pData[i * 2 + 2]));
        }
        dealPreset(preStation);
        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    private void writePresetValue(int position, int value) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);

        if (radioType.contains("FM")) {
            item_temp.setText((value / 100f) + "");
        } else {
            item_temp.setText(value + "");
        }
        item_temp.setChecked(false);
        item_temp.setBackground(R.drawable.radio_preset_n);
    }

    String radioType = "FM";

    public String dealChannel(int channel) {
        String radio_type = "FM";
        if (channel == 0x01) {
            radio_type = "FM1";
        } else if (channel == 0x02) {
            radio_type = "FM2";
        } else if (channel == 0x10) {
            radio_type = "AM";
        } else if (channel == 0x11) {
            radio_type = "AM1";
        } else if (channel == 0x12) {
            radio_type = "AM2";
        }
        radioType = radio_type;
        return radio_type;
    }

    private void ReadRadioStatus(byte[] pData) {
        if ((pData[3] & 0xFF) == 0x00) {
            int scaneStatus = Util.getData(pData[5], 5);
            if (scaneStatus == 1) {
                mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_p);
            } else {
                mRadioData.getItem_status_scan().setBackground(R.drawable.btn_status_scan_n);
            }
            int st = Util.getData(pData[5], 7);
            if (st == 1) {
                mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_p);
            } else {
                mRadioData.getItem_status_stereo().setBackground(R.drawable.btn_status_stereo_n);
            }
            String radio_type = dealChannel(Util.get1byteToShort(pData[4]));
            mRadioData.getItem_tv_type().setText(radio_type);

            int Frequency = ((pData[7] & 0xFF) << 8) | (pData[6] & 0xFF);
            if (radio_type.contains("FM")) {
                float freq = Frequency * 0.01f;
                mRadioData.getItem_tv_freq().setText("" + freq);
                mRadioData.getItem_tv_unit().setText("MHz");
            } else {
                mRadioData.getItem_tv_freq().setText("" + Frequency);
                mRadioData.getItem_tv_unit().setText("KHz");
            }

            int preStation = Util.getData(pData[5], 0, 3);
            dealPreset(preStation);
        }
        if ((pData[3] & 0xFF) == 0x01) {
            String radio_type = dealChannel(Util.get1byteToShort(pData[4]));
            mRadioData.getItem_tv_type().setText(radio_type);
            float unit = 0.01f;
            if (radio_type.contains("FM")) {
                unit = 0.01f;
            } else {
                unit = 1f;
            }
            ArrayList<I_Radio_Item> list = mRadioData.getList_preset_item();
            list.get(0).setText((((pData[6] & 0xFF) << 8) | (pData[5] & 0xFF)) * unit + "");
            list.get(1).setText((((pData[8] & 0xFF) << 8) | (pData[7] & 0xFF)) * unit + "");
            list.get(2).setText((((pData[10] & 0xFF) << 8) | (pData[9] & 0xFF)) * unit + "");
            list.get(3).setText((((pData[12] & 0xFF) << 8) | (pData[11] & 0xFF)) * unit + "");
            list.get(4).setText((((pData[14] & 0xFF) << 8) | (pData[13] & 0xFF)) * unit + "");
            list.get(5).setText((((pData[16] & 0xFF) << 8) | (pData[15] & 0xFF)) * unit + "");
        }
        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    int selectRadioItem = 1;
    @Override
    public void callBackOnRadioClick(View v) {
        byte[] radioCmd = new byte[4];
        radioCmd[0] = (byte) 0x84;
        radioCmd[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.btn_pre_set_1:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x01;
                selectRadioItem = 1;
                break;
            case R.id.btn_pre_set_2:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x02;
                selectRadioItem = 2;
                break;
            case R.id.btn_pre_set_3:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x03;
                selectRadioItem = 3;
                break;
            case R.id.btn_pre_set_4:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x04;
                selectRadioItem = 4;
                break;
            case R.id.btn_pre_set_5:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x05;
                selectRadioItem = 5;
                break;
            case R.id.btn_pre_set_6:
                radioCmd[2] = (byte) 0x20;
                radioCmd[3] = (byte) 0x06;
                selectRadioItem = 6;
                break;
            case R.id.btn_save:
                radioCmd[2] = (byte) 0x21;
                radioCmd[3] = (byte) selectRadioItem;
                break;
            case R.id.btn_radio_seek_up:
                radioCmd[2] = (byte) 0x26;
                radioCmd[3] = 0x00;
//                selectRadioItem++;
//                if (selectRadioItem > 6) {
//                    selectRadioItem = 6;
//                }
                break;
            case R.id.btn_radio_seek_down:
                radioCmd[2] = (byte) 0x25;
                radioCmd[3] = 0x00;
//                selectRadioItem--;
//                if (selectRadioItem < 1) {
//                    selectRadioItem = 1;
//                }
                break;
            case R.id.btn_scan:
                radioCmd[2] = (byte) 0x24;
                radioCmd[3] = 0x00;
                break;

        }
        sendCmdToCan(radioCmd, radioCmd.length);

    }

    /**
     * 子类需实现具体功能
     *
     * @param v
     */
    @Override
    public void callBackOnRadioLongClick(View v) {
        byte[] radioCmd = new byte[4];
        radioCmd[0] = (byte) 0x84;
        radioCmd[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.btn_radio_seek_up:
                radioCmd[2] = (byte) 0x23;
                radioCmd[3] = 0x00;
                break;
            case R.id.btn_radio_seek_down:
                radioCmd[2] = (byte) 0x22;
                radioCmd[3] = 0x00;
                break;
        }
        sendCmdToCan(radioCmd, radioCmd.length);
    }

    @Override
    public void callBackOnRadioTouch(View v, MotionEvent event) {
        super.callBackOnRadioTouch(v, event);
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]&0xFF){
            case 0x16:
                readCarInfo(pData,size);
                break;
            case 0x1D:
            case 0x1E:
                readRadarInfo(pData, size);
                break;
            case 0x20:
                if(pData[3] == 0x01){
                    handleSWCPress(pData[2]&0xFF);
                }else if(pData[3] == 0x00){
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x24:
                readDoorInfo(pData,size);
                break;
            case 0x28:
                readAirInfo(pData);
                break;
            case 0x29:
                readAngleInfo(pData);
                break;
            case 0x30:
                readVersionInfo(pData,size);
                break;
            case (byte) 0x31:
                readEQValueInfo(pData, size);
                break;
            case (byte) 0x32:
                readEQCTRLInfo(pData, size);
                break;
            case (byte) 0x35:
                readCarInfo(pData, size);
                break;
            case (byte)0x1F:
                ReadPowerInfo(pData,size);
                break;
            case 0x60:
                readSystemModeInfo(pData, size);
                break;
            case 0x50:
                readCarInfo(pData,size);
                break;
            case 0x61:
                readCDInfo(pData, size);
                break;
            case 0x62:
                //判断源是radio还是CD
                if (pData[2] == 0x02) {
                    readCDInfo(pData, size);
                } else if (pData[2] == 0x01) {
                    ReadRadioStatus(pData);
                }
                break;
            case 0x64:
                readPanelInfo(pData);
                break;
            case 0x65:
                readRockerInfo(pData);
                break;
        }
        return false;
    }
    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList(){
        return myCarInfoList;
    }
    //瞬时油耗
    ICarInfoItem item_0x3500= new CarInfoItem();
    //加油后平均油耗
    ICarInfoItem item_0x3502= new CarInfoItem();
    //可行驶里程
    ICarInfoItem item_0x3504= new CarInfoItem();
    //平均速度
    ICarInfoItem item_0x3506= new CarInfoItem();
    //行驶里程
    ICarInfoItem item_0x3508= new CarInfoItem();
    ICarInfoItem item_0x16 = new CarInfoItem();
    ICarInfoItem item_0x50 = new CarInfoItem();


    private void readCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
            myCarInfoList.clear();
        }
        if ((pData[0]&0xff) == 0x16){
            item_0x16.setTitle(getStr(R.string.UnitSpeed));
            item_0x16.setValue(String.format("%.1f", Util.get2byteToInt(pData[3],pData[2])/16f)+"km/h");

            if (!myCarInfoList.contains(item_0x16)) {
                myCarInfoList.add(item_0x16);
            }
        } else if ((pData[0]&0xff) == 0x35) {
            float temp_oil= (Util.get1byteToShort(pData[2])*256+Util.get1byteToShort(pData[3])) / 10;
            item_0x3500.setTitle(getStr(R.string.instantoil));
            if(temp_oil==0xffff) {
                item_0x3500.setValue("_._");
            }else{
                item_0x3500.setValue(Util.floatCutOne(temp_oil)+"  l/100km ");
            }
            if (!myCarInfoList.contains(item_0x3500)) {
                myCarInfoList.add(item_0x3500);
            }

            float averag_oil= (Util.get1byteToShort(pData[4])*256+Util.get1byteToShort(pData[5])) / 10;
            item_0x3502.setTitle(getStr(R.string.averageoil_add));
            if(averag_oil==0xffff) {
                item_0x3502.setValue("_._");
            }else{
                item_0x3502.setValue(Util.floatCutOne(averag_oil)+"  l/100km ");
            }
            if (!myCarInfoList.contains(item_0x3502)) {
                myCarInfoList.add(item_0x3502);
            }

            float distance_able= Util.get1byteToShort(pData[6])*256+Util.get1byteToShort(pData[7]);
            item_0x3504.setTitle(getStr(R.string.Distance_able));
            if(averag_oil==0xffff) {
                item_0x3504.setValue("_._");
            }else{
                item_0x3504.setValue(Util.floatCutOne(distance_able)+"  km");
            }
            if (!myCarInfoList.contains(item_0x3504)) {
                myCarInfoList.add(item_0x3504);
            }

            float averSpeed= Util.get1byteToShort(pData[8])*256+Util.get1byteToShort(pData[9]);
            item_0x3506.setTitle(getStr(R.string.AverSpeed));
            if(averag_oil==0xffff) {
                item_0x3506.setValue("_._");
            }else{
                item_0x3506.setValue(Util.floatCutOne(averSpeed)+"  km/h");
            }
            if (!myCarInfoList.contains(item_0x3506)) {
                myCarInfoList.add(item_0x3506);
            }

            float distance= Util.get1byteToShort(pData[10])*256+Util.get1byteToShort(pData[11]);
            item_0x3508.setTitle(getStr(R.string.Distance));
            if(averag_oil==0xffff) {
                item_0x3508.setValue("_._");
            }else{
                item_0x3508.setValue(Util.floatCutOne(distance)+"  km");
            }
            if (!myCarInfoList.contains(item_0x3508)) {
                myCarInfoList.add(item_0x3508);
            }
        } else if ((pData[0]&0xff) == 0x50) {
            item_0x50.setTitle(getStr(R.string.bnr_ford_rotation));
            item_0x50.setValue(Util.get2byteToInt(pData[3],pData[2])+"rpm");

            if (!myCarInfoList.contains(item_0x50)) {
                myCarInfoList.add(item_0x50);
            }
        }


        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingInfo(byte[] pData, int size) {
        item_0x5001.setShowValue((Util.get1byteToShort(pData[2]) + (256 * Util.get1byteToShort(pData[3])))+" rpm");

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void handleSWCPress(int keycode) {
        if(mCurrentSWCKeyCode != 0 || mbSWCLongPress == true){
            //按键尚未释放，当前键值不为0
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        //
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x13:
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
            case 0x1C:
            case 0x1D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x16:
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x1E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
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
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    //
    private void readRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x1E) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 5);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 5);
            if (Util.getData(pData[6], 7, 7) == 0) {
                mRadarVedioView.SetRadarDisplay(2, true);
            }
            else {
                mRadarVedioView.SetRadarDisplay(0, true);
            }
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, pData[0]);
        }
        if (pData[0] == 0x1D) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 5);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 5);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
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
                    level_temp = 1;
                } else if (radarData == 0) {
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

    // 车门数据有变化才刷新
    int old_door_data;
    private void readDoorInfo(byte[] pData, int size) {

        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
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

    private int temp_unit = 0;
    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if(Util.getData(pData[6],5) == 1){//AQS
            air_obj.cycleMode(3);
        }else {
            if (Util.getData(pData[2], 5) == 0) {//Out
                air_obj.cycleMode(2);
            } else if (Util.getData(pData[2], 5) == 1) {//In
                air_obj.cycleMode(1);
            }
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.maxFront(Util.getData(pData[2],1));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.frontDisFog(Util.getData(pData[3],7));
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        temp_unit = Util.getData(pData[6], 0); // 0 摄氏度 1 华氏度
        air_obj.setLeftTemp(getTemp(pData[4]));
        air_obj.setRightTemp(getTemp(pData[5]));
        air_obj.rearDisFog(Util.getData(pData[6],6));

        mCanbusData.outdoortemp = ((pData[7]&0xFF)*0.5f - 40) +"℃";

        air_obj.setAutoSwing(Util.getData(pData[9], 3));
        if (((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show)) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[0]);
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

    private String getTemp(byte data){
        String tmpString = " ";
        if (temp_unit == 0) {
            if ((data & 0xFF) == 0x00) {
                tmpString = "LO";
            } else if ((data & 0xFF) == 0x1F) {
                tmpString = "HI";
            } else {
                float Temp = 0;
                if(Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D){
                    Temp = (float) (17.5 + Util.get1byteToShort(data)
                            * 0.5f);
                    tmpString = String.format("%.1f", Temp) + "℃";
                }
            }
        }
        else {
            int Temp = 0;
            if ((data & 0xFF) == 0x00) {
                tmpString = "LO";
            } else if ((data & 0xFF) == 0x1F) {
                tmpString = "HI";
            } else {
                if(Util.get1byteToShort(data) >= 0x01 && Util.get1byteToShort(data) <= 0x1D){
                    Temp = (Util.get1byteToShort(data) + 64);
                    tmpString = String.format("%d", Temp) + mServiceContext.getString(R.string.Fahrenheit);
                }
            }

        }
        return tmpString;
    }

    private void readAngleInfo(byte[] pData){
        char eps = 0;
        int direction;
        int data;
        data = Util.get2byteToInt((byte) (pData[3]&0x0F), pData[2]);
        if (Util.getData(pData[3], 3) == 1) {//负
            direction = -1;// right
            data = 0xFFF - data;
        } else {
            direction = 1; // left
        }
        if (data >= 380) {
            data = 380;
        }
        eps = (char) (data / 7);

        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, eps);
    }

    private void readVersionInfo(byte[] pData, int size){
        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, size-1);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    //功放
    private void readEQValueInfo(byte[] pData, int size) {
        if (mCanbusData.m_bFad != (byte) Util.getData(pData[2], 4, 7)) {
            mCanbusData.m_bFad = (byte) Util.getData(pData[2], 4, 7);
        }

        if (mCanbusData.m_bBal != (byte) Util.getData(pData[2], 0, 3)) {
            mCanbusData.m_bBal = (byte) Util.getData(pData[2], 0, 3);
        }

        if (mCanbusData.m_bBass != (byte) Util.getData(pData[3], 4, 7)) {
            mCanbusData.m_bBass = (byte) Util.getData(pData[3], 4, 7);
        }

        if (mCanbusData.m_bTre != (byte) Util.getData(pData[3], 0, 3)) {
            mCanbusData.m_bTre = (byte) Util.getData(pData[3], 0, 3);
        }

        if (mCanbusData.m_bMid != (byte) Util.getData(pData[4], 4, 7)) {
            mCanbusData.m_bMid = (byte) Util.getData(pData[4], 4, 7);
        }

        if (mCanbusData.m_bAsl != (byte) Util.getData(pData[4], 0, 3)) {
            mCanbusData.m_bAsl = (byte) Util.getData(pData[4], 0, 3);
        }

        if (mCanbusData.m_bCurrVol != pData[5]) {
            mCanbusData.m_bCurrVol = pData[5];
        }
        if (mCanbusData.m_bPSel != (byte) Util.getData(pData[6], 4,5)) {
            mCanbusData.m_bPSel = (byte) Util.getData(pData[6], 4,5);
        }

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void readEQCTRLInfo(byte[] pData, int size) {
        mCanbusData.m_bRearPANode = (byte) Util.getData(pData[2], 1);
        mCanbusData.m_bPAPower = (byte) Util.getData(pData[2], 6);
        mCanbusData.m_bMute = (byte) Util.getData(pData[2], 7);

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[0]);
    }

    //设置 - 方控模式控制
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    //转速信息
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting_rotation = new MenuItem();

    ISettingItem item_system_mode = new SettingItem();
    /////车速&转速主动上报间隔////////////
    ISettingItem item_rotation_time = new SettingItem();
    //车速主动上报间隔
    ISettingItem item_speed_time = new SettingItem();
    //转速信息
    ISettingItem item_0x5001 = new SettingItem();
    //轨迹类型
    ISettingItem item_0x8450 = new SettingItem();

    private void initSetting() {
        Object[][] rotation_time = {{"0"}
                , {"000000"  }};
        item_rotation_time.setItemDialogObject(rotation_time);
        item_rotation_time.setItemTitleRid(R.string.bnr_ford_rotation_time);
        item_rotation_time.setItemTitle(getStr(R.string.bnr_ford_rotation_time));
        item_rotation_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_rotation_time.setItemIndexMax(255);
        item_rotation_time.setItemIndexMin(0);
        item_rotation_time.setUnit("ms");

        Object[][] speed_time= {{"0"}
                , {"000000"  }};
        item_speed_time.setItemDialogObject(speed_time);
        item_speed_time.setItemTitleRid(R.string.bnr_ford_speed_time);
        item_speed_time.setItemTitle(getStr(R.string.bnr_ford_speed_time));
        item_speed_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_speed_time.setItemIndexMax(255);
        item_speed_time.setItemIndexMin(0);
        item_speed_time.setUnit("ms");

        item_system_mode.setItemTitle(getStr(R.string.setting_system_mode));
        String[][] str_system_mode = {
                { getStr(R.string.post_installed_host), getStr(R.string.original_host) },
                { "E30100", "E30101" } };
        item_system_mode.setItemDialogStr(str_system_mode);

        item_0x5001.setItemTitle(getStr(R.string.raise_rotaion));
        String[][] dialogStr01 = {
                { "0 rpm" },
                { "0"} };
        item_0x5001.setItemDialogStr(dialogStr01);
        item_0x5001.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item_0x8450.setItemTitle(getStr(R.string.track_type));
        String[][] dialogStre8450 = {
                { "0","1","2","3"},
                { "84025000","84025001","84025002","84025003"} };
        item_0x8450.setItemDialogStr(dialogStre8450);
        item_0x8450.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        settingList.clear();

        settingList = addToSettingItem(settingList, item_rotation_time);
        settingList = addToSettingItem(settingList, item_speed_time);
        settingList = addToSettingItem(settingList, item_0x8450);
        settingList = addToSettingItem(settingList, item_system_mode);

        menuSetting_rotation.setMenuTitle("Setting");
        menuSetting_rotation.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting_rotation);
        //allMenu = addToMenu(allMenu, menuSetting_control);
    }

    private void readSystemModeInfo(byte[] pData, int size){
        item_system_mode.setItemIndex(pData[2]);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    //多媒体信息（原车CD，不加原车收音）
    private void readCDInfo(byte[] pData, int size){

        if(pData[0] == 0x61){
            mCanbusData.disk1Status = Util.getData(pData[2], 0);
            mCanbusData.disk2Status = Util.getData(pData[2], 1);
            mCanbusData.disk3Status = Util.getData(pData[2], 2);
            mCanbusData.disk4Status = Util.getData(pData[2], 3);
            mCanbusData.disk5Status = Util.getData(pData[2], 4);
            mCanbusData.disk6Status = Util.getData(pData[2], 5);
            //
            mCanbusData.diskState = Util.getData(pData[3], 4, 7);
            mCanbusData.errStatus = Util.getData(pData[3], 0, 3);
            mCanbusData.currentDisk = Util.getData(pData[4], 0, 3);

            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        if(pData[0] == 0x62){
            if(pData[2] > 0x00 && pData[2] <=0x03){
                //	mICBMManager.request(AppMode.AUX);
            }
            if(pData[2] == 0x02){
                mCanbusData.currentDisk = Util.getData(pData[4], 0, 3);
                mCanbusData.repeatState = Util.getData(pData[5], 4, 7);
                mCanbusData.randomState = Util.getData(pData[5], 0,3);
                mCanbusData.totalSong = Util.get2byteToInt(pData[7], pData[6]);
                mCanbusData.currentSong = Util.get2byteToInt(pData[9], pData[8]);
                mCanbusData.currentTimeH = pData[13]&0xFF;
                mCanbusData.currentTimeM = pData[14]&0xFF;
                mCanbusData.currentTimeS = pData[15]&0xFF;
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    //面板按键
    private void readPanelInfo(byte[] pData) {
        if ((pData[3] & 0xff) == 1) {
            if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
                return;
            }
            mbSWCLongPress = false;
            mSWCKeyIntervalTime = System.currentTimeMillis();
            mHandler.removeMessages(SWC_LONG_PRESS);
            switch (pData[2] & 0xFF) {
                case 1:
                case 2:
                case 3:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                    break;
                case 4:
                case 9:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                    break;
                case 5:
                case 6:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    break;
                case 7:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                    break;
                case 8:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                    break;
                case 10://AUDIO
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    break;
                case 11:
                    dealAirSet();
                    break;
                default:
                    break;
            }

        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    //摇杆
    private void readRockerInfo(byte[] pData) {
        if ((pData[3] & 0xff) == 1) {
            handleRockerPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void handleRockerPress(int keycode){
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01://上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02://右上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03://右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04://右下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05://下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06://左下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07://左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08://左上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10://顺时针
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11://逆时针
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            //
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case (byte)0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    //空调反控指令
    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        return dealAirTouch(v, event);
    }

    public boolean dealAirTouch(View v, MotionEvent event) {
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x01;
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x03;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x02;
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2] = 0x05;
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2] = 0x04;
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x0A;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x09;
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x12;
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x14;
                break;
            case R.id.air_set_auto:
                cmdByte[2] = 0x15;
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x17;
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x24;
                break;
            case R.id.air_autoswing:
                cmdByte[2] = 0x3C;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
        }
        return super.callBackOnTouch(v, event);
    }

    //3s发送一次车型
    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Time t = new Time();
        t.setToNow();
        if (t.second % 3 == 0) {
            byte[] carty = new byte[3];
            carty[0] = (byte) 0xe2;
            carty[1] = 0x01;
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_TOYOTA_05_10_FJ_L){
                carty[2] = (byte) 0x70;
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_TOYOTA_05_10_FJ){
                carty[2] = (byte) 0x71;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_TOYOTA_05_15_TACOMA_L) {
                carty[2] = (byte) 0x6a;
            }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_LZ_TOYOTA_05_15_TACOMA) {
                carty[2] = (byte) 0x6a;
            }
            sendCmdToCan(carty, carty.length);
        }
        SendTime();
    }

    private int  preMin = -1;
    private void SendTime() {
        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        Calendar mCalendar = Calendar.getInstance();

        if (preMin != mCalendar.get(Calendar.MINUTE)) {

            preMin = mCalendar.get(Calendar.MINUTE);
            byte[] set_data = new byte[4];
            set_data[0] = (byte) 0x84;
            set_data[1] = (byte) 0x02;
            set_data[2] = (byte) 0x51;
            set_data[3] = (byte) 0x01;

            sendCmdToCan(set_data, set_data.length);
        }
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.track_type))) {
            iSettingItem.setItemIndex(which);
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.setting_system_mode))){
            iSettingItem.setItemIndex(which);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        int currentValue_rotation = 0;
        byte[] cmdArr_rotation = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte[] cmdArr_speed = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if (currentValue_rotation > 0) {
                item_rotation_time.setItemIndex(currentValue_rotation - 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation - 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex() * 100 + "ms");
            cmdArr_rotation = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed > 0) {
                item_speed_time.setItemIndex(currentValue_speed - 1);
                cmdArr_speed[2] = (byte) (currentValue_speed - 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        int currentValue_rotation = 0;
        byte[] cmdArr_rotation = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte[] cmdArr_speed = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if(currentValue_rotation < 255) {
                item_rotation_time.setItemIndex(currentValue_rotation + 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation + 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex()*100 + "ms");
            cmdArr_rotation = null;
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed < 255) {
                item_speed_time.setItemIndex(currentValue_speed + 1);
                cmdArr_speed[2] = (byte) (currentValue_speed + 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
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
}
