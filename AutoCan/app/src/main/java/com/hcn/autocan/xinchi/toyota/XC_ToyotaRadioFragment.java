package com.hcn.autocan.xinchi.toyota;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2020/6/24
 * Description:
 */
public class XC_ToyotaRadioFragment extends BaseFragment implements View.OnClickListener,
		View.OnLongClickListener {

	TextView radioState,radioBand,radioFreq,radioUnit;
	Button preset1, preset2, preset3, preset4, preset5, preset6;

	XC_ToyotaCanData mCanbusData;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_radio;
	}

	@Override
	protected void initView() {
		mCanbusData = (XC_ToyotaCanData)
				CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		radioState = (TextView)findViewById(R.id.radio_state);
		radioBand = (TextView)findViewById(R.id.radio_band);
		radioFreq = (TextView)findViewById(R.id.radio_freq);
		radioUnit = (TextView)findViewById(R.id.radio_unit);
		preset1 = (Button) findViewById(R.id.preset1);
		preset1.setOnClickListener(this);
		preset1.setOnLongClickListener(this);
		preset2 = (Button) findViewById(R.id.preset2);
		preset2.setOnClickListener(this);
		preset2.setOnLongClickListener(this);
		preset3 = (Button) findViewById(R.id.preset3);
		preset3.setOnClickListener(this);
		preset3.setOnLongClickListener(this);
		preset4 = (Button) findViewById(R.id.preset4);
		preset4.setOnClickListener(this);
		preset4.setOnLongClickListener(this);
		preset5 = (Button) findViewById(R.id.preset5);
		preset5.setOnClickListener(this);
		preset5.setOnLongClickListener(this);
		preset6 = (Button) findViewById(R.id.preset6);
		preset6.setOnClickListener(this);
		preset6.setOnLongClickListener(this);
		findViewById(R.id.button_page).setVisibility(View.GONE);
		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanRadioUI){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null)
			return;
		preset1.setText(mCanbusData.preset1);
		preset2.setText(mCanbusData.preset2);
		preset3.setText(mCanbusData.preset3);
		preset4.setText(mCanbusData.preset4);
		preset5.setText(mCanbusData.preset5);
		preset6.setText(mCanbusData.preset6);
		radioBand.setText(mCanbusData.curBand);
		radioFreq.setText(mCanbusData.curFreq);
		resetPresetBg();
		switch(mCanbusData.presetNum){
			case 1:
				preset1.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
			case 2:
				preset2.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
			case 3:
				preset3.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
			case 4:
				preset4.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
			case 5:
				preset5.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
			case 6:
				preset6.setBackgroundResource(R.drawable.air_btn_1_n);
				break;
		}
		if(mCanbusData.radioState == 0) {
			radioState.setText(getString(R.string.idle));
		}else if(mCanbusData.radioState == 1) {
			radioState.setText(getString(R.string.scanning));
		}else if(mCanbusData.radioState == 2) {
			radioState.setText(getString(R.string.internal_search)+getString(R.string.Middle));
		}
		if(mCanbusData.curBand.equals("AM")){
			radioUnit.setText("kHz");
		}else{
			radioUnit.setText("MHz");
		}
	}

	private void resetPresetBg(){
		preset1.setBackgroundResource(R.drawable.air_btn_n);
		preset2.setBackgroundResource(R.drawable.air_btn_n);
		preset3.setBackgroundResource(R.drawable.air_btn_n);
		preset4.setBackgroundResource(R.drawable.air_btn_n);
		preset5.setBackgroundResource(R.drawable.air_btn_n);
		preset6.setBackgroundResource(R.drawable.air_btn_n);
	}

	@Override
	public void onClick(View v) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x8A;
		data[1] = 0x02;
		if(mCanbusData.curBand.equals("AM")) {
			data[2] = 0x04;
		}else{
			data[2] = 0x05;
		}
		switch (v.getId()) {
			case R.id.preset1:
				data[3] = 0x01;
				break;
			case R.id.preset2:
				data[3] = 0x02;
				break;
			case R.id.preset3:
				data[3] = 0x03;
				break;
			case R.id.preset4:
				data[3] = 0x04;
				break;
			case R.id.preset5:
				data[3] = 0x05;
				break;
			case R.id.preset6:
				data[3] = 0x06;
				break;
		}
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
	}

	@Override
	public boolean onLongClick(View v) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x8A;
		data[1] = 0x02;
		data[2] = 0x03;
		switch (v.getId()) {
			case R.id.preset1:
				data[3] = 0x01;
				break;
			case R.id.preset2:
				data[3] = 0x02;
				break;
			case R.id.preset3:
				data[3] = 0x03;
				break;
			case R.id.preset4:
				data[3] = 0x04;
				break;
			case R.id.preset5:
				data[3] = 0x05;
				break;
			case R.id.preset6:
				data[3] = 0x06;
				break;
		}
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
		return true;
	}
}
