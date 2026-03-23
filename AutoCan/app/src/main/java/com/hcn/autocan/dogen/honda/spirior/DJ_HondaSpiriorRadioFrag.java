package com.hcn.autocan.dogen.honda.spirior;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.Honda.CanbusData_HDF1;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2020/6/9
 * Description:
 * 原车收音信息显示与按键控制
 */
public class DJ_HondaSpiriorRadioFrag extends BaseFragment implements View.OnClickListener,
		View.OnLongClickListener {

	CanbusData_HDF1 mCanbusData;

	TextView tvBand,tvFreq,tvPreset,tvState;
	ArrayList<Button> preset = new ArrayList<>();
	Button btnTuneDown,btnTuneUp,btnSeekDown,btnSeekUp,btnBand,btnScan,btnPresetScan,btnAutoStore;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_honda_siprior_radio;
	}

	@Override
	protected void initView() {
		mCanbusData = (CanbusData_HDF1) CanApp.GetInstance().getCanService()
				.getBaseDecorder().getCanbusData();
		tvBand = (TextView) findViewById(R.id.tv_band);
		tvFreq = (TextView) findViewById(R.id.tv_freq);
		tvPreset = (TextView) findViewById(R.id.tv_preset);
		tvState = (TextView) findViewById(R.id.tv_state);

		preset.clear();
		preset.add((Button)findViewById(R.id.preset1));
		preset.add((Button)findViewById(R.id.preset2));
		preset.add((Button)findViewById(R.id.preset3));
		preset.add((Button)findViewById(R.id.preset4));
		preset.add((Button)findViewById(R.id.preset5));
		preset.add((Button)findViewById(R.id.preset6));
		preset.add((Button)findViewById(R.id.preset7));
		preset.add((Button)findViewById(R.id.preset8));
		preset.add((Button)findViewById(R.id.preset9));
		preset.add((Button)findViewById(R.id.preset10));
		preset.add((Button)findViewById(R.id.preset11));
		preset.add((Button)findViewById(R.id.preset12));
		for(int i=0; i<12; i++){
			preset.get(i).setOnClickListener(this);
			preset.get(i).setOnLongClickListener(this);
			preset.get(i).setText((i+1)+"");
		}
		btnTuneDown = (Button) findViewById(R.id.tuneDown);
		btnTuneDown.setText("TuneDown");
		btnTuneDown.setOnClickListener(this);
		btnTuneUp = (Button) findViewById(R.id.tuneUp);
		btnTuneUp.setText("TuneUp");
		btnTuneUp.setOnClickListener(this);
		btnSeekDown = (Button) findViewById(R.id.seekDown);
		btnSeekDown.setText("SeekDown");
		btnSeekDown.setOnClickListener(this);
		btnSeekUp = (Button) findViewById(R.id.seekUp);
		btnSeekUp.setText("SeekUp");
		btnSeekUp.setOnClickListener(this);
		btnBand = (Button) findViewById(R.id.band);
		btnBand.setText("Band");
		btnBand.setOnClickListener(this);
		//
		btnScan = (Button) findViewById(R.id.scan);
		btnScan.setText("Scan");
		btnScan.setOnClickListener(this);
		btnPresetScan = (Button) findViewById(R.id.presetScan);
		btnPresetScan.setText("PresetScan");
		btnPresetScan.setOnClickListener(this);
		btnAutoStore = (Button) findViewById(R.id.autoStore);
		btnAutoStore.setText("AutoStore");
		btnAutoStore.setOnClickListener(this);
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
		if(mCanbusData == null )
			return;
		if(mCanbusData.mBand == 0) {
			tvBand.setText("FM");
		}else if(mCanbusData.mBand == 1) {
			tvBand.setText("AM");
		}else if(mCanbusData.mBand == 2) {
			tvBand.setText("FM1");
		}else if(mCanbusData.mBand == 3) {
			tvBand.setText("AM1");
		}else if(mCanbusData.mBand == 4) {
			tvBand.setText("FM2");
		}else if(mCanbusData.mBand == 5) {
			tvBand.setText("AM2");
		}
		if(mCanbusData.mBand % 2 == 0) {
			tvFreq.setText((mCanbusData.mFreq/10.0f) + "MHz");
		}else{
			tvFreq.setText(mCanbusData.mFreq+"kHz");
		}
		tvPreset.setText(getString(R.string.hw_08teana_rd2)+mCanbusData.mPreset);
		if(mCanbusData.mRadioState == 0) {
			tvState.setText(getString(R.string.idle));
		}else if(mCanbusData.mRadioState == 1) {
			tvState.setText(getString(R.string.scanning));
		}else if(mCanbusData.mRadioState == 2) {
			tvState.setText(getString(R.string.refreshing));
		}
		if(mCanbusData.presetValue.size() < 12){
			mCanbusData.presetValue.clear();
			for(int i=0; i <12; i++){
				mCanbusData.presetValue.add("87.5");
			}
		}
		for(int j=0; j< 12; j++){
			preset.get(j).setText((j+1)+"("+mCanbusData.presetValue.get(j)+")");
		}
	}

	private int scan,presetScan,autoStore = 0;
	@Override
	public void onClick(View v) {
		byte[] data =new byte[4];
		data[0] = 0x02;
		data[1] = (byte) 0xF1;
		switch(v.getId()){
			case R.id.tuneDown:
				data[2] = 0x01;
				data[3] = 0x00;
				break;
			case R.id.tuneUp:
				data[2] = 0x01;
				data[3] = 0x01;
				break;
			case R.id.seekDown:
				data[2] = 0x02;
				data[3] = 0x00;
				break;
			case R.id.seekUp:
				data[2] = 0x02;
				data[3] = 0x01;
				break;
			case R.id.band:
				data[2] = 0x03;
				if(mCanbusData.mBand %2 == 0) {
					data[3] = 0x00;//AM
				}else{
					data[3] = 0x01;//FM
				}
				break;
			case R.id.scan:
				data[2] = 0x05;
				if(scan == 0){
					data[3] = 0x01;
					btnScan.setBackgroundResource(R.drawable.air_btn_bg_1);
					scan = 1;
				}else{
					data[3] = 0x00;
					btnScan.setBackgroundResource(R.drawable.air_btn_bg_2);
					scan = 0;
				}
				break;
			case R.id.presetScan:
				data[2] = 0x06;
				if(presetScan == 0){
					data[3] = 0x01;
					btnPresetScan.setBackgroundResource(R.drawable.air_btn_bg_1);
					presetScan =1;
				}else{
					data[3] = 0x00;
					btnPresetScan.setBackgroundResource(R.drawable.air_btn_bg_2);
					presetScan =0;
				}
				break;
			case R.id.autoStore:
				data[2] = 0x07;
				if(autoStore == 0){
					data[3] = 0x01;
					btnAutoStore.setBackgroundResource(R.drawable.air_btn_bg_1);
					autoStore = 1;
				}else{
					data[3] = 0x00;
					btnAutoStore.setBackgroundResource(R.drawable.air_btn_bg_2);
					autoStore = 0;
				}
				break;
			case R.id.preset1:
				data[2] = 0x04;
				data[3] = 0x01;
				break;
			case R.id.preset2:
				data[2] = 0x04;
				data[3] = 0x02;
				break;
			case R.id.preset3:
				data[2] = 0x04;
				data[3] = 0x03;
				break;
			case R.id.preset4:
				data[2] = 0x04;
				data[3] = 0x04;
				break;
			case R.id.preset5:
				data[2] = 0x04;
				data[3] = 0x05;
				break;
			case R.id.preset6:
				data[2] = 0x04;
				data[3] = 0x06;
				break;
			case R.id.preset7:
				data[2] = 0x04;
				data[3] = 0x07;
				break;
			case R.id.preset8:
				data[2] = 0x04;
				data[3] = 0x08;
				break;
			case R.id.preset9:
				data[2] = 0x04;
				data[3] = 0x09;
				break;
			case R.id.preset10:
				data[2] = 0x04;
				data[3] = 0x0A;
				break;
			case R.id.preset11:
				data[2] = 0x04;
				data[3] = 0x0B;
				break;
			case R.id.preset12:
				data[2] = 0x04;
				data[3] = 0x0C;
				break;
		}
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
	}

	@Override
	public boolean onLongClick(View v) {
		byte[] data =new byte[4];
		data[0] = 0x02;
		data[1] = (byte) 0xF1;
		data[2] = 0x08;
		switch(v.getId()){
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
			case R.id.preset7:
				data[3] = 0x07;
				break;
			case R.id.preset8:
				data[3] = 0x08;
				break;
			case R.id.preset9:
				data[3] = 0x09;
				break;
			case R.id.preset10:
				data[3] = 0x0A;
				break;
			case R.id.preset11:
				data[3] = 0x0B;
				break;
			case R.id.preset12:
				data[3] = 0x0C;
				break;
		}
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
		return false;
	}
}
