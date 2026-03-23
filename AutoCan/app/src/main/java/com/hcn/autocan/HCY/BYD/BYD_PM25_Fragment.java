package com.hcn.autocan.HCY.BYD;

import android.os.Bundle;
import android.view.TextureView;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.TextView;
import android.widget.ToggleButton;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.dogen.BYD.DogenBYDCanData;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;
import com.hcn.util.ConvertHelper;

public class BYD_PM25_Fragment extends BaseFragment implements OnCheckedChangeListener{

	ToggleButton accCheck,windowCheck,doorCheck,inCheck,outCheck,timeCheck;
	TextView valueIn, valueOut, rankIn, rankOut, highValueAlarm, showOnlyValue;
	CanDataBYD mCanData;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.byd_pm25_layout;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		accCheck = findViewById(R.id.byd_acc_check);
		accCheck.setOnCheckedChangeListener(this);
		windowCheck = findViewById(R.id.byd_window_check);
		windowCheck.setOnCheckedChangeListener(this);
		doorCheck = findViewById(R.id.byd_door_check);
		doorCheck.setOnCheckedChangeListener(this);
		inCheck = findViewById(R.id.byd_carin_check);
		inCheck.setOnCheckedChangeListener(this);
		outCheck = findViewById(R.id.byd_carout_check);
		outCheck.setOnCheckedChangeListener(this);
		timeCheck = findViewById(R.id.byd_30min_check);
		timeCheck.setOnCheckedChangeListener(this);
		
		valueIn = findViewById(R.id.byd_value_in);
		valueOut = findViewById(R.id.byd_value_out);
		rankIn = findViewById(R.id.byd_rank_in);
		rankOut = findViewById(R.id.byd_rank_out);
		highValueAlarm = findViewById(R.id.byd_high_value);
		showOnlyValue = findViewById(R.id.byd_show_only_value);
		
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		mCanData = (CanDataBYD) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (DogenBYDCanData.CanCarInfo==type) {
            accCheck.setChecked(mCanData.setACCCheck==1?true:false);
            doorCheck.setChecked(mCanData.setDoorCheck==1?true:false);
            inCheck.setChecked(mCanData.setCarInnerCheck==1?true:false);
            outCheck.setChecked(mCanData.setCarOuterCheck==1?true:false);
            timeCheck.setChecked(mCanData.set30minCheck==1?true:false);
            valueIn.setText(mCanData.valueCarInner+"");
            valueOut.setText(mCanData.valueCarOuter+"");
            rankIn.setText(getRank(mCanData.rankCarInner));
            rankOut.setText(getRank(mCanData.rankCarOuter));
			highValueAlarm.setText(getStrAlarm(mCanData.highAlarmValue));
			showOnlyValue.setText(getStrShowOnly(mCanData.showOnlyValue));
        }
	}

	private String getRank(int data){
		String result = getString(R.string.media_mdi_invalid);
		switch(data){
		case 1:
			result = getString(R.string.bnr_jp_you);
			break;
		case 2:
			result = getString(R.string.bnr_jp_liang);
			break;
		case 3:
			result = getString(R.string.bnr_jp_qd_worst);
			break;
		case 4:
			result = getString(R.string.bnr_jp_mid_worst);
			break;
		case 5:
			result = getString(R.string.bnr_jp_zd_worst);
			break;
		case 6:
			result = getString(R.string.bnr_jp_yz_worst);
			break;
		
		}
		return result;
	}

	private String getStrShowOnly(int data){
		String result = getString(R.string.media_mdi_invalid);
		switch(data) {
			case 1:
				result = getString(R.string.byd_inside);
				break;
			case 2:
				result = getString(R.string.byd_outside);
				break;
		}
		return result;
	}

	private String getStrAlarm(int data){

		if(data == 1){
			return getString(R.string.super_high_alarm_1);
		}

		return getString(R.string.super_high_alarm_0);
	}

	
	@Override
	public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.OD_BYD_V17){
			switch(buttonView.getId()){
				case R.id.byd_acc_check:
					mCanData.setACCCheck = isChecked?1:0;
					if(mCanData.setACCCheck == 1){
						sendStringCmd("740103");
					}
					break;
				case R.id.byd_door_check:
					mCanData.setDoorCheck = isChecked?1:0;
					if(mCanData.setDoorCheck == 1){
						sendStringCmd("740104");
					}
					break;
				case R.id.byd_carin_check:
					mCanData.setCarInnerCheck = isChecked?1:0;
					if(mCanData.setCarInnerCheck == 1){
						sendStringCmd("740101");
					}
					break;
				case R.id.byd_carout_check:
					mCanData.setCarOuterCheck = isChecked?1:0;
					if(mCanData.setCarOuterCheck == 1){
						sendStringCmd("740102");
					}
					break;
				case R.id.byd_30min_check:
					mCanData.set30minCheck = isChecked?1:0;
					if(mCanData.set30minCheck == 1){
						sendStringCmd("740105");
					}
					break;
			}
			return;//全兼容V17文档用0x74,不走下面0x78
		}
		//
		switch(buttonView.getId()){
		case R.id.byd_acc_check:
			mCanData.setACCCheck = isChecked?1:0;
			break;
		case R.id.byd_window_check:
			mCanData.setWindowCheck = isChecked?1:0;
			//开窗检测无指令
			break;
		case R.id.byd_door_check:
			mCanData.setDoorCheck = isChecked?1:0;
			break;
		case R.id.byd_carin_check:
			mCanData.setCarInnerCheck = isChecked?1:0;
			break;
		case R.id.byd_carout_check:
			mCanData.setCarOuterCheck = isChecked?1:0;
			break;
		case R.id.byd_30min_check:
			mCanData.set30minCheck = isChecked?1:0;
			break;
		}
		byte[] data = new byte[3];
		data[0] = 0x78;
		data[1] = 0x01;
		data[2] = (byte)(128*mCanData.setCarInnerCheck
				+64*mCanData.setCarOuterCheck
				+32*mCanData.setACCCheck
				+16*mCanData.setDoorCheck
				+8*mCanData.set30minCheck);
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
	}

	public void sendStringCmd(String str){
		byte [] cmdArr=null;
		cmdArr= ConvertHelper.hexString2ByteArray(str);
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(cmdArr,cmdArr.length);
	}
}
