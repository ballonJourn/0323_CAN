package com.hcn.autocan.raise.GS;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2019/10/15
 * Description:
 */
public class NewEnergyFragment extends BaseFragment implements View.OnClickListener, CheckBox.OnCheckedChangeListener {

    GS_CanbusData mCanbusData = null;
    LinearLayout linear_power,linear_power2;
    Button chargeNow, fromHourAdd, fromHourSub, toHourAdd, toHourSub, fromMinAdd, fromMinSub, toMinAdd, toMinSub;
    TextView fromHour,fromMin,toHour,toMin,startTime,electriRank,powerStream,text_power_percent,text_estimated_range;
    CheckBox isCycle,hasMonday,hasTuesday,hasWensday,hasThursday,hasFriday,hasSaturday,hasSunday,iPedal,ultimate_Energy_Saving,long_distance_winter,eco_switch,creep_switch;
    Spinner recycleRank,drivingMode,batteryInsulation,charging_limit,discharge_threshold;
    @Override
    protected int setLayoutResouceId() {
        return R.layout.new_energy_frag;
    }

    public void setInvisible(){
        linear_power.setVisibility(View.GONE);
        linear_power2.setVisibility(View.GONE);
    }
    @Override
    protected void initView() {
        if(mActivity.getCanService() != null){
            mCanbusData = (GS_CanbusData) mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        linear_power=findViewById(R.id.linear_power);
        linear_power2=findViewById(R.id.linear_power2);
        chargeNow = findViewById(R.id.btn_charge_now);
        chargeNow.setOnClickListener(this);
        fromHourAdd = findViewById(R.id.add_from_hour);
        fromHourAdd.setOnClickListener(this);
        fromHourSub = findViewById(R.id.sub_from_hour);
        fromHourSub.setOnClickListener(this);
        toHourAdd = findViewById(R.id.add_to_hour);
        toHourAdd.setOnClickListener(this);
        toHourSub = findViewById(R.id.sub_to_hour);
        toHourSub.setOnClickListener(this);
        fromMinAdd = findViewById(R.id.add_from_min);
        fromMinAdd.setOnClickListener(this);
        fromMinSub = findViewById(R.id.sub_from_min);
        fromMinSub.setOnClickListener(this);
        toMinAdd = findViewById(R.id.add_to_min);
        toMinAdd.setOnClickListener(this);
        toMinSub = findViewById(R.id.sub_to_min);
        toMinSub.setOnClickListener(this);
        //
        fromHour=findViewById(R.id.from_hour);
        fromMin=findViewById(R.id.from_min);
        toHour=findViewById(R.id.to_hour);
        toMin=findViewById(R.id.to_min);
        startTime=findViewById(R.id.text_start_time);
        electriRank=findViewById(R.id.text_electric_rank);
        powerStream=findViewById(R.id.text_power_stream);
        text_power_percent=findViewById(R.id.text_power_percent);
        text_estimated_range=findViewById(R.id.text_estimated_range);
        //
        isCycle=findViewById(R.id.isCycle);
        isCycle.setOnCheckedChangeListener(this);
        hasMonday=findViewById(R.id.hasMonday);
        hasMonday.setOnCheckedChangeListener(this);
        hasTuesday=findViewById(R.id.hasTuesday);
        hasTuesday.setOnCheckedChangeListener(this);
        hasWensday=findViewById(R.id.hasWendsday);
        hasWensday.setOnCheckedChangeListener(this);
        hasThursday=findViewById(R.id.hasThursday);
        hasThursday.setOnCheckedChangeListener(this);
        hasFriday=findViewById(R.id.hasFriday);
        hasFriday.setOnCheckedChangeListener(this);
        hasSaturday=findViewById(R.id.hasSaturday);
        hasSaturday.setOnCheckedChangeListener(this);
        hasSunday=findViewById(R.id.hasSunday);
        hasSunday.setOnCheckedChangeListener(this);
        iPedal=findViewById(R.id.i_pedal);
        iPedal.setOnCheckedChangeListener(this);
        ultimate_Energy_Saving=findViewById(R.id.ultimate_energy_saving);
        ultimate_Energy_Saving.setOnCheckedChangeListener(this);
        long_distance_winter=findViewById(R.id.long_distance_winter);
        long_distance_winter.setOnCheckedChangeListener(this);
        eco_switch=findViewById(R.id.eco_switch);
        eco_switch.setOnCheckedChangeListener(this);
        creep_switch=findViewById(R.id.creep);
        creep_switch.setOnCheckedChangeListener(this);
        recycleRank=findViewById(R.id.energy_recycle_rank);
        recycleRank.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                Log.i("hkh","recycle position :"+position);
                if(mCanbusData.energyRank != position){
//                    Log.i("hkh"," recycle click !! :");
                    mCanbusData.energyRank = position;
                    byte[] cmd = new byte[4];
                    cmd[0]= (byte) 0xA9;
                    cmd[1]=0x02;
                    cmd[2]=0x03;
                    cmd[3]= (byte) mCanbusData.energyRank;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        drivingMode=findViewById(R.id.energy_driving_mode);
        drivingMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                Log.i("hkh","DriveMode position :"+position);
                if(mCanbusData.energyDriveMode != position){
//                    Log.i("hkh"," DriveMode click !! :");
                    mCanbusData.energyDriveMode = position+1;
                    byte[] cmd = new byte[4];
                    cmd[0]= (byte) 0xA9;
                    cmd[1]=0x02;
                    cmd[2]=0x05;
                    cmd[3]= (byte) mCanbusData.energyDriveMode;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        batteryInsulation=findViewById(R.id.energy_battery_insulation);
        batteryInsulation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                Log.i("hkh"," Battery position :"+position);
                if(mCanbusData.energyBattery != position){
//                    Log.i("hkh"," Battery click !! :");
                    if(position == 0){
                        mCanbusData.energyBattery = 0xF;
                    }else{
                        mCanbusData.energyBattery = position;
                    }
                    byte[] cmd = new byte[4];
                    cmd[0]= (byte) 0xA9;
                    cmd[1]=0x02;
                    cmd[2]=0x06;
                    cmd[3]= (byte) mCanbusData.energyBattery;

                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        charging_limit=findViewById(R.id.charging_limit);
        charging_limit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                Log.i("hkh"," Battery position :"+position);
                if(mCanbusData.charging_limit != position){
//                    Log.i("hkh"," Battery click !! :");
                    if(position == 0){
                        mCanbusData.charging_limit = 0xF;
                    }else{
                        mCanbusData.charging_limit = position;
                    }
                    byte[] cmd = new byte[4];
                    cmd[0]= (byte) 0xA9;
                    cmd[1]=0x02;
                    cmd[2]=0x09;
                    cmd[3]= (byte) mCanbusData.charging_limit;

                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        discharge_threshold=findViewById(R.id.discharge_threshold);
        discharge_threshold.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                Log.i("hkh"," Battery position :"+position);
                if(mCanbusData.discharge_threshold != position){
//                    Log.i("hkh"," Battery click !! :");
                    if(position == 0){
                        mCanbusData.discharge_threshold = 0xF;
                    }else{
                        mCanbusData.discharge_threshold = position;
                    }
                    byte[] cmd = new byte[4];
                    cmd[0]= (byte) 0xA9;
                    cmd[1]=0x02;
                    cmd[2]=0x0A;
                    cmd[3]= (byte) mCanbusData.discharge_threshold;

                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        if (AutoCanBusType.eCBT_RAISE_TRUMPCHI_22_AIRTREK_EV!= CanApp.getCanBusType()&&AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES!= CanApp.getCanBusType()){
            setInvisible();
        }
    }

    @Override
    protected void initData(Bundle arguments) {

    }

    @Override
    public void Refresh(int type, int canID) {
        if(type == CanBaseData.CanSetUIType2){
            updateUI();
        }
    }

    private void updateUI(){
        fromHour.setText(mCanbusData.orderTimeFromHour+"");
        fromMin.setText(mCanbusData.orderTimeFromMin+"");
        toHour.setText(mCanbusData.orderTimeToHour+"");
        toMin.setText(mCanbusData.orderTimeToMin+"");
        startTime.setText(mCanbusData.startDay+getString(R.string._day)
                +mCanbusData.startHour+getString(R.string._hour)
                +mCanbusData.startMin+getString(R.string._minute));
        electriRank.setText(mCanbusData.electricRank+"");
        powerStream.setText(mCanbusData.powerStream+"");
        text_power_percent.setText(mCanbusData.powerPercent+"%");
        text_estimated_range.setText(mCanbusData.estimated_range*25+"km");
        //
        isCycle.setChecked(mCanbusData.isCycle==0);//0isCycle
        hasMonday.setChecked(mCanbusData.hasMonday==1);
        hasTuesday.setChecked(mCanbusData.hasTuesday==1);
        hasWensday.setChecked(mCanbusData.hasWendsday==1);
        hasThursday.setChecked(mCanbusData.hasThursday==1);
        hasFriday.setChecked(mCanbusData.hasFriday==1);
        hasSaturday.setChecked(mCanbusData.hasSaturday==1);
        hasSunday.setChecked(mCanbusData.hasSunday==1);
        iPedal.setChecked(mCanbusData.i_pedal==1);
        ultimate_Energy_Saving.setChecked(mCanbusData.ultimate_energy_saving==1);
        long_distance_winter.setChecked(mCanbusData.long_distance_winter==1);
        eco_switch.setChecked(mCanbusData.eco==1);
        creep_switch.setChecked(mCanbusData.creep==1);
        //
        recycleRank.setSelection(mCanbusData.energyRank<3?mCanbusData.energyRank:0,true);
        drivingMode.setSelection(mCanbusData.energyDriveMode<2?mCanbusData.energyDriveMode:0,true);
        batteryInsulation.setSelection(mCanbusData.energyBattery<13?mCanbusData.energyBattery:0,true);
        charging_limit.setSelection(mCanbusData.charging_limit<12?mCanbusData.charging_limit:0,true);
    }

    @Override
    public void onClick(View v) {

        switch(v.getId()) {
            case R.id.btn_charge_now:
                byte[] cmd = new byte[4];
                cmd[0]=(byte)0xA9;
                cmd[1]=0x02;
                cmd[2]=0x01;
                cmd[3]=0x01;
                mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
                return;
            case R.id.add_from_hour:
                if(mCanbusData.orderTimeFromHour<3)
                	mCanbusData.orderTimeFromHour++;
                break;
            case R.id.sub_from_hour:
                if(mCanbusData.orderTimeFromHour>0)
                    mCanbusData.orderTimeFromHour--;
                break;
            case R.id.add_from_min:
                if(mCanbusData.orderTimeFromMin<59)
                    mCanbusData.orderTimeFromMin++;
                break;
            case R.id.sub_from_min:
                if(mCanbusData.orderTimeFromMin>0)
                    mCanbusData.orderTimeFromMin--;
                break;
            case R.id.add_to_hour:
                if(mCanbusData.orderTimeToHour<3)
                    mCanbusData.orderTimeToHour++;
                break;
            case R.id.sub_to_hour:
                if(mCanbusData.orderTimeToHour > 0)
                    mCanbusData.orderTimeToHour--;
                break;
            case R.id.add_to_min:
                if(mCanbusData.orderTimeToMin<59)
                    mCanbusData.orderTimeToMin++;
                break;
            case R.id.sub_to_min:
                if(mCanbusData.orderTimeToMin>0)
                    mCanbusData.orderTimeToMin--;
                break;
        }
        sendReserveCmd();
        updateUI();
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
        switch(compoundButton.getId()){
            case R.id.isCycle:
                if(isChecked){
                    mCanbusData.isCycle=0;
                }else{
                    mCanbusData.isCycle=1;
                }
                break;
            case R.id.hasMonday:
                if(isChecked){
                    mCanbusData.hasMonday=1;
                }else{
                    mCanbusData.hasMonday=0;
                }
                break;
            case R.id.hasTuesday:
                if(isChecked){
                    mCanbusData.hasTuesday=1;
                }else{
                    mCanbusData.hasTuesday=0;
                }
                break;
            case R.id.hasWendsday:
                if(isChecked){
                    mCanbusData.hasWendsday=1;
                }else{
                    mCanbusData.hasWendsday=0;
                }
                break;
            case R.id.hasThursday:
                if(isChecked){
                    mCanbusData.hasThursday=1;
                }else{
                    mCanbusData.hasThursday=0;
                }
                break;
            case R.id.hasFriday:
                if(isChecked){
                    mCanbusData.hasFriday=1;
                }else{
                    mCanbusData.hasFriday=0;
                }
                break;
            case R.id.hasSaturday:
                if(isChecked){
                    mCanbusData.hasSaturday=1;
                }else{
                    mCanbusData.hasSaturday=0;
                }
                break;
            case R.id.hasSunday:
                if(isChecked){
                    mCanbusData.hasSunday=1;
                }else{
                    mCanbusData.hasSunday=0;
                }
                break;
            case R.id.ultimate_energy_saving:
                if(isChecked){
                    mCanbusData.ultimate_energy_saving=1;
                }else{
                    mCanbusData.ultimate_energy_saving=2;
                }
                sendCheckCmd((byte) 0x07,mCanbusData.ultimate_energy_saving);
                break;
            case R.id.long_distance_winter:
                if(isChecked){
                    mCanbusData.long_distance_winter=1;
                }else{
                    mCanbusData.long_distance_winter=2;
                }
                sendCheckCmd((byte) 0x08,mCanbusData.long_distance_winter);
                break;
            case R.id.eco_switch:
                if(isChecked){
                    mCanbusData.eco=1;
                }else{
                    mCanbusData.eco=2;
                }
                sendCheckCmd((byte) 0x0C,mCanbusData.eco);
                break;
            case R.id.creep:
                if(isChecked){
                    mCanbusData.creep=1;
                }else{
                    mCanbusData.creep=2;
                }
                sendCheckCmd((byte) 0x0B,mCanbusData.creep);
                break;
            case R.id.i_pedal:
                if(isChecked){
                    mCanbusData.i_pedal=1;
                }else{
                    mCanbusData.i_pedal=2;
                }
                sendCheckCmd((byte) 0x04,mCanbusData.i_pedal);
//                byte[] cmd = new byte[4];
//                cmd[0]=(byte)0xA9;
//                cmd[1]=0x02;
//                cmd[2]=0x04;
//                cmd[3]=(byte)mCanbusData.i_pedal;
//                mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmd, cmd.length);
//                updateUI();
                return;
        }
        sendReserveCmd();
//        updateUI();
    }
    private void sendCheckCmd(byte cmd,int value){
        byte[] cmdArr = new byte[4];
        cmdArr[0]=(byte)0xA9;
        cmdArr[1]=0x02;
        cmdArr[2]=cmd;
        cmdArr[3]=(byte)value;
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdArr, cmdArr.length);
    }

    private void sendReserveCmd(){
        byte[] data = new byte[8];
        data[0]=(byte)0xA9;
        data[1]=0x06;
        data[2]=0x02;
        data[3]=(byte)((mCanbusData.orderTimeFromHour>>6)&0x07);
        data[4]=(byte)((mCanbusData.orderTimeFromMin&0x3F) | ((mCanbusData.orderTimeFromHour<<6)&0xC0));
        data[5]=(byte)((mCanbusData.orderTimeToHour>>6)&0x07);
        data[6]=(byte)((mCanbusData.orderTimeToMin&0x3F) | ((mCanbusData.orderTimeToHour<<6)&0xC0));
        data[7]=(byte)(mCanbusData.isCycle
                +mCanbusData.hasMonday*2
                +mCanbusData.hasTuesday*4
                +mCanbusData.hasWendsday*8
                +mCanbusData.hasThursday*16
                +mCanbusData.hasFriday*32
                +mCanbusData.hasSaturday*64
                +mCanbusData.hasSunday*128);
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

}
