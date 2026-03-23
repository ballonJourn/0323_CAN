package com.hcn.autocan.raise.Ford;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2020/8/7
 * Description:
 * 19蒙迪欧混动[仅横屏]
 * 混动示意图与整车能量状态
 */
public class RaiseFordHybridPowerFrag extends BaseFragment {

	CanData_Raise_Ford mCanbusData;

	View driver2motor, motor2engine, battery2motor, battery2other, battery2hvac, battery2charge,
		fuel2engine, driver2engine, motor2enginew;
	TextView state, chargingTime, engineReaason;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_raise_ford_hybrid_power;
	}

	@Override
	protected void initView() {
		mCanbusData = (CanData_Raise_Ford) CanApp.GetInstance().getCanService().getBaseDecorder()
				.getCanbusData();
		driver2motor = findViewById(R.id.fl_driver2motor);
		motor2engine = findViewById(R.id.fl_motor2engine);
		battery2motor = findViewById(R.id.fl_battery2motor);
		battery2other = findViewById(R.id.fl_battery2other);
		battery2hvac = findViewById(R.id.fl_battery2hvac);
		battery2charge = findViewById(R.id.fl_battery2charge);
		fuel2engine = findViewById(R.id.fl_fuel2engine);
		driver2engine = findViewById(R.id.fl_driver2engine);
		motor2enginew = findViewById(R.id.fl_motor2engine_white);
		state = (TextView) findViewById(R.id.state);
		chargingTime = (TextView) findViewById(R.id.charging_time);
		engineReaason = (TextView) findViewById(R.id.engine_reason);
		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanBattery){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null) return;
		if(mCanbusData.driver2motor == 1){
			driver2motor.setVisibility(View.VISIBLE);
		}else{
			driver2motor.setVisibility(View.GONE);
		}
		if(mCanbusData.motor2engine == 1){
			motor2engine.setVisibility(View.VISIBLE);
		}else{
			motor2engine.setVisibility(View.GONE);
		}
		if(mCanbusData.battery2motor == 1){
			battery2motor.setVisibility(View.VISIBLE);
		}else{
			battery2motor.setVisibility(View.GONE);
		}
		if(mCanbusData.battery2other == 1){
			battery2other.setVisibility(View.VISIBLE);
		}else{
			battery2other.setVisibility(View.GONE);
		}
		if(mCanbusData.battery2hvac == 1){
			battery2hvac.setVisibility(View.VISIBLE);
		}else{
			battery2hvac.setVisibility(View.GONE);
		}
		if(mCanbusData.battery2charge == 1){
			battery2charge.setVisibility(View.VISIBLE);
		}else{
			battery2charge.setVisibility(View.GONE);
		}
		if(mCanbusData.fuel2engine == 1){
			fuel2engine.setVisibility(View.VISIBLE);
		}else{
			fuel2engine.setVisibility(View.GONE);
		}
		if(mCanbusData.driver2engine == 1){
			driver2engine.setVisibility(View.VISIBLE);
		}else{
			driver2engine.setVisibility(View.GONE);
		}
		if(mCanbusData.motor2enginew == 1){
			motor2enginew.setVisibility(View.VISIBLE);
		}else{
			motor2enginew.setVisibility(View.GONE);
		}
		//
		String str = getString(R.string.state)+": ";
		switch (mCanbusData.powerState){
			case 0x01:
				str+=getString(R.string.hybrid_driver);
				break;
			case 0x02:
				str+=getString(R.string.high_voltage_battery_charging);
				break;
			case 0x03:
				str+=getString(R.string.idle_speed);
				break;
			case 0x04:
				str+=getString(R.string.idle_speed_charging);
				break;
			case 0x05:
				str+=getString(R.string.electric_driver);
				break;
			case 0x06:
				str+=getString(R.string.engine_driver);
				break;
			case 0x07:
				str+=getString(R.string.already_remote_start);
				break;
			case 0x08:
				str+=getString(R.string.finish_charging);
				break;
			case 0x09:
				str+=getString(R.string.finish_fast_charging);
				break;
			case 0x0A:
				str+=getString(R.string.fast_charging_now);
				break;
		}
		state.setText(str);
		//
		String str2 = getString(R.string.when_finish_charging)+"\n"
				+(mCanbusData.powerTimeH/10.0f) + getString(R.string.str_H_time)+"(HI)\n"
				+(mCanbusData.powerTimeL/10.0f) + getString(R.string.str_H_time)+"(LO)\n"
				+getString(R.string.hw_gm_battery_power)+mCanbusData.powerBattery+"%";
		chargingTime.setText(str2);
		//
		String str3 = getString(R.string.reason_for_engine_on)+"\n";
		switch(mCanbusData.engineReason1){
			case 0x01:
				str3+="·"+getString(R.string.desire_for_driver_power)+"\n";
				break;
			case 0x02:
				str3+="·"+getString(R.string.car_speed_too_fast)+"\n";
				break;
			case 0x03:
				str3+="·"+getString(R.string.desire_for_heater)+"\n";
				break;
			case 0x04:
				str3+="·"+getString(R.string.neutral_position)+"\n";
				break;
			case 0x05:
				str3+="·"+getString(R.string.engine_temp_low)+"\n";
				break;
			case 0x06:
				str3+="·"+getString(R.string.battery_is_charging)+"\n";
				break;
			case 0x07:
				str3+="·"+getString(R.string.low_speed_position)+"\n";
				break;
			case 0x08:
				str3+="·"+getString(R.string.running_properly)+"\n";
				break;
			case 0x09:
				str3+="·"+getString(R.string.low_using_rate)+"\n";
				break;
			case 0x0A:
				str3+="·"+getString(R.string.fuel_mantenance)+"\n";
				break;
			case 0x0B:
				str3+="·"+getString(R.string.start_the_engine_brake)+"\n";
				break;
			case 0x0C:
				str3+="·"+getString(R.string.temperature_of_battery)+"\n";
				break;
		}
		switch(mCanbusData.engineReason2){
			case 0x01:
				str3+="·"+getString(R.string.desire_for_driver_power)+"\n";
				break;
			case 0x02:
				str3+="·"+getString(R.string.car_speed_too_fast)+"\n";
				break;
			case 0x03:
				str3+="·"+getString(R.string.desire_for_heater)+"\n";
				break;
			case 0x04:
				str3+="·"+getString(R.string.neutral_position)+"\n";
				break;
			case 0x05:
				str3+="·"+getString(R.string.engine_temp_low)+"\n";
				break;
			case 0x06:
				str3+="·"+getString(R.string.battery_is_charging)+"\n";
				break;
			case 0x07:
				str3+="·"+getString(R.string.low_speed_position)+"\n";
				break;
			case 0x08:
				str3+="·"+getString(R.string.running_properly)+"\n";
				break;
			case 0x09:
				str3+="·"+getString(R.string.low_using_rate)+"\n";
				break;
			case 0x0A:
				str3+="·"+getString(R.string.fuel_mantenance)+"\n";
				break;
			case 0x0B:
				str3+="·"+getString(R.string.start_the_engine_brake)+"\n";
				break;
			case 0x0C:
				str3+="·"+getString(R.string.temperature_of_battery)+"\n";
				break;
		}
		engineReaason.setText(str3);
	}
}
