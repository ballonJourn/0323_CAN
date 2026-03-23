package com.hcn.autocan.xinchi.honda;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2020/6/12
 * Description:
 */
public class XC_HondaDisplayFragment extends BaseFragment {

	CanData_XC_Honda mCanbusData;

	View layoutMenuList, layoutTime, layoutIcon, layoutCode, layoutTel;
	TextView listType,list1,list2,list3,timeFuction,hourMinute,iconFuction,phoneSignal,phoneBattery,
		codeInfo,telInfo;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_display_xc_honda;
	}

	@Override
	protected void initView() {
		mCanbusData = (CanData_XC_Honda)
				CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		layoutMenuList = findViewById(R.id.menu_list);
		layoutTime = findViewById(R.id.time);
		layoutIcon = findViewById(R.id.icon);
		layoutCode = findViewById(R.id.code);
		layoutTel = findViewById(R.id.tel);
		//
		listType = (TextView) findViewById(R.id.list_type);
		list1 = (TextView) findViewById(R.id.list1);
		list2 = (TextView) findViewById(R.id.list2);
		list3 = (TextView) findViewById(R.id.list3);
		timeFuction = (TextView) findViewById(R.id.time_function);
		hourMinute = (TextView) findViewById(R.id.hour_minute);
		iconFuction = (TextView) findViewById(R.id.icon_function);
		phoneSignal = (TextView) findViewById(R.id.signal);
		phoneBattery = (TextView) findViewById(R.id.battery);
		codeInfo = (TextView) findViewById(R.id.code_info);
		telInfo = (TextView) findViewById(R.id.tel_info);
		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanCarPC){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null) return;
		switch (mCanbusData.listType){
			case 0x20:
				listType.setText(R.string.main_menu_list);
				break;
			case 0x30:
				listType.setText(R.string.voice_menu_list);
				break;
			case 0x40:
				listType.setText(R.string.play_menu_list);
				break;
			case 0x50:
				listType.setText(R.string.time_menu_list);
				break;
			default:
				listType.setText("");
				break;
		}
		list1.setText(mCanbusData.list1);
		list2.setText(mCanbusData.list2);
		list3.setText(mCanbusData.list3);
		//
		if(mCanbusData.timeFunction == 0x00){
			layoutTime.setVisibility(View.GONE);
		}else{
			layoutTime.setVisibility(View.VISIBLE);
			if(mCanbusData.timeFunction == 0x01) {
				timeFuction.setText(R.string.display_time);
			}else if(mCanbusData.timeFunction == 0x02) {
				timeFuction.setText(R.string.adjust_time);
			}
			else if(mCanbusData.timeFunction == 0x03) {
				timeFuction.setText(R.string.adjust_hour);
			}
			else if(mCanbusData.timeFunction == 0x04) {
				timeFuction.setText(R.string.adjust_minute);
			}
			String hour = "--";
			String minute = "--";
			if(mCanbusData.timeHour>=0 && mCanbusData.timeHour<=23){
				hour = mCanbusData.timeHour+"";
			}
			if(mCanbusData.timeMinute>=0 && mCanbusData.timeMinute<=59){
				minute = mCanbusData.timeMinute+"";
			}
			hourMinute.setText(hour +" : "+ minute);
		}
		String icon = "  ";
		if((mCanbusData.iconFunction&0x10) != 0){
			icon+="TA  ";
		}
		if((mCanbusData.iconFunction&0x08) != 0){
			icon+="BT  ";
		}
		if((mCanbusData.iconFunction&0x04) != 0){
			icon+="MP3  ";
		}
		if((mCanbusData.iconFunction&0x02) != 0){
			icon+="WMA  ";
		}
		if((mCanbusData.iconFunction&0x01) != 0){
			icon+="USB  ";
		}
		iconFuction.setText(icon);
		if(mCanbusData.hasPhoneInfo == 1){
			phoneSignal.setText(getString(R.string.phone_signal)+":"+mCanbusData.phoneSignal);
			phoneBattery.setText(getString(R.string.phone_battery)+":"+mCanbusData.phoneBattery);
		}else{
			phoneSignal.setText("");
			phoneBattery.setText("");
		}
		if(mCanbusData.hasCode == 1){
			layoutCode.setVisibility(View.VISIBLE);
			codeInfo.setText(mCanbusData.codeInfo);
		}else{
			layoutCode.setVisibility(View.GONE);
		}
		if(mCanbusData.hasTel == 1){
			layoutTel.setVisibility(View.VISIBLE);
			telInfo.setText(mCanbusData.telInfo);
		}else{
			layoutTel.setVisibility(View.GONE);
		}
	}
}
