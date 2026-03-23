package com.hcn.autocan.oudi.LOGISTICS;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

public class OD_LOGISTICS_Decorder extends CanDataBaseDecorder {

    private CanBaseData mCanbusData=null;
    private ArrayList<IMenuItem> allMenu=new ArrayList<>();
    private IAir air_obj=null;
    protected CanAirWindowDisp mAirView = null;

    int[] AIR_VISIBLE={
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_up,
            R.id.air_set_auto,
            R.id.air_set_auto_swing
    };
    int[] AIR_INVISIBLE={
            R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_right_heat,
            R.id.air_set_ac
    };


    public OD_LOGISTICS_Decorder(Context mContext) {
        super(mContext);
        mCanbusData=getCanbusData();
        air_obj = new AIR();
        air_obj.setVisibleID(AIR_VISIBLE);
        air_obj.setInvisibleID(AIR_INVISIBLE);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        initSetting();
        initCarInfo();
    }

    IMenuItem menuItem=new MenuItem();
    ArrayList<ISettingItem> settingList=new ArrayList<>();


    private void initSetting(){

    }
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    int[][] Menu = {
            {R.drawable.can_air, R.string.main_carAir},
//            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.str_air_conditioner_info},
    };

    @Override
    public void RequestData() {
        sendStringCmd("810101");
    }
    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return Menu;
    }
    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if(imageID == R.drawable.can_setting){
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class
                            .getName());
        }else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }
    ArrayList<ICarInfoItem> myCarInfoList=new ArrayList<>();

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    private void addToCarInfo(ICarInfoItem iCarInfoItem){
        if (myCarInfoList!=null){
            if (!myCarInfoList.contains(iCarInfoItem)){
                myCarInfoList.add(iCarInfoItem);
            }
        }
    }

    ICarInfoItem info_innerTemp=new CarInfoItem();
    ICarInfoItem info_condenser_fan_status=new CarInfoItem();
    ICarInfoItem info_cool_warm_fan=new CarInfoItem();
    ICarInfoItem info_evaporator_temperature=new CarInfoItem();
    ICarInfoItem info_air_malfunction=new CarInfoItem();
    private void initCarInfo(){
        info_innerTemp.setTitle(getStr(R.string.str_indoor_temperature));

        info_condenser_fan_status.setTitle(getStr(R.string.str_air_conditioner_condenser_fan_status));

        info_cool_warm_fan.setTitle(getStr(R.string.str_cooling_heating_air));

        info_evaporator_temperature.setTitle(getStr(R.string.str_evaporator_temperature));

        info_air_malfunction.setTitle(getStr(R.string.str_air_conditioner_fault_status));

        addToCarInfo(info_innerTemp);
        addToCarInfo(info_condenser_fan_status);
        addToCarInfo(info_cool_warm_fan);
        addToCarInfo(info_evaporator_temperature);
        addToCarInfo(info_air_malfunction);
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData==null){
            mCanbusData=new CanBaseData() {};
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]){
            case 0x22:
                readAirInfo(pData);
                break;
            case 0x7F:
                readVersionInfo(pData,size);
                break;
        }

        return false;
    }
    private void readVersionInfo(byte[] pData,int size){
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
        NotifyUI(mCanbusData, pData[1]);
    }



    private int tempValue=0;
    private int windLevel=0;
    private int cycleMode=0;
    private int power=0;
    private void readAirInfo(byte[] pData){

        info_innerTemp.setValue((pData[3]-40)+getStr(R.string.Centigrade));
        info_cool_warm_fan.setValue(Util.getData(pData[4],4)==0x01?getStr(R.string.str_warm_air):getStr(R.string.str_cool_air));
        info_condenser_fan_status.setValue(Util.getData(pData[4],7)==0x01?getStr(R.string.ON):getStr(R.string.OFF));
        info_evaporator_temperature.setValue((pData[7]-40)+getStr(R.string.Centigrade));
        info_air_malfunction.setValue(getMalfunction(pData[5]));

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData,0);

        tempValue=(pData[2]-40);
        air_obj.setLeftTemp(tempValue+getStr(R.string.Centigrade));

        if (Util.getData(pData[4],0,2)==0x00){
            air_obj.windMode(MyContants.WM_PARALLEL);
        }else if (Util.getData(pData[4],0,2)==0x01){
            air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
        }else if (Util.getData(pData[4],0,2)==0x02){
            air_obj.windMode(MyContants.WM_DOWN);
        }else if (Util.getData(pData[4],0,2)==0x03){
            air_obj.windMode(MyContants.WM_UP_DOWN);
        }else if (Util.getData(pData[4],0,2)==0x04){
            air_obj.windMode(MyContants.WM_UP);
        }
        cycleMode=Util.getData(pData[4],3);
        air_obj.cycleMode(Util.getData(pData[4],3)+1);


        air_obj.setHeat(Util.getData(pData[4],6));
        air_obj.setCool(Util.getData(pData[4],5));

        air_obj.windLevelMax(7);
        windLevel=Util.getData(pData[6],0,3);
        air_obj.windLevel(windLevel);
        if (Util.getData(pData[6],4,5)==0x01){
            air_obj.BigAuto(1);
        }else {
            air_obj.BigAuto(0);
        }

        if (Util.getData(pData[6],4,5)==0x02){
            air_obj.setAutoSwing(1);
        }else {
            air_obj.setAutoSwing(0);
        }

        power=Util.getData(pData[6],7);
        air_obj.airPower(Util.getData(pData[6],7));

        if (((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show)) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData,0);

    }

    private String getMalfunction(byte status){
        switch (status){
            case 0x01:
                return getStr(R.string.str_fan_fault);
            case 0x02:
                return getStr(R.string.str_compressor_high_voltage_disconnect);
            case 0x03:
                return getStr(R.string.str_ac_pressure_switch_fault_normal_level);
            case 0x04:
                return getStr(R.string.str_evaporator_sensor_fault);
            case 0x05:
                return getStr(R.string.str_car_temp_sensor_fault);
            case 0x06:
                return getStr(R.string.str_power_fault);
            case 0x07:
                return getStr(R.string.str_can_communication_fault);
            case 0x08:
                return getStr(R.string.str_ptc_thermal_switch_fault);
            case 0x09:
                return getStr(R.string.str_pdu_communication_fault);
            case 0x10:
                return getStr(R.string.str_tms_communication_fault);
            default:
                return getStr(R.string.df_no_fault);
        }
    }

    @Override
    public void handleSWCPress(int keycode) {

    }

    @Override
    public void handleSWCRelease(int keycode) {

    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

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
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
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
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] data = new  byte[4];
        data[0] = (byte) 0x87;
        data[1] = 0x02;
        switch (v.getId()){
            case R.id.air_set_air_off_on:
                data[2]=0x06;
                if (power==0x00){
                    data[3]=0x01;
                }else  if (power==0x01){
                    data[3]=0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                data[2]=0x01;
                tempValue++;
                data[3]= (byte) tempValue;
                break;
            case R.id.air_set_left_t_dec:
                data[2]=0x01;
                tempValue--;
                data[3]= (byte) tempValue;
                break;
            case R.id.air_set_wind_palle:
                data[2]=0x02;
                data[3]=0x00;
                break;
            case R.id.air_set_wind_pall_down:
                data[2]=0x02;
                data[3]=0x01;
                break;
            case R.id.air_set_wind_down:
                data[2]=0x02;
                data[3]=0x02;
                break;
            case R.id.air_set_wind_up_down:
                data[2]=0x02;
                data[3]=0x03;
                break;
            case R.id.air_set_wind_up:
                data[2]=0x02;
                data[3]=0x04;
                break;
            case R.id.air_set_fan_add:
                data[2]=0x04;
                if (windLevel<7){
                    windLevel++;
                    data[3]= (byte) windLevel;
                }
                break;
            case R.id.air_set_fan_dec:
                data[2]=0x04;
                if (windLevel>0){
                    windLevel--;
                    data[3]= (byte) windLevel;
                }
                break;
            case R.id.air_set_auto:
                data[2]=0x04;
                data[3]=0x01;
                break;
            case R.id.air_set_auto_swing:
                data[2]=0x04;
                data[3]=0x02;
                break;
            case R.id.air_set_cycle_btn:
                data[2]=0x03;
                if (cycleMode==0x00){
                    data[3]=0x01;
                }else  if (cycleMode==0x01){
                    data[3]=0x00;
                }
                break;
        }
        if (event.getAction()==MotionEvent.ACTION_MOVE){
            sendCmdToCan(data,data.length);
        }

        return super.callBackOnTouch(v, event);
    }
}
