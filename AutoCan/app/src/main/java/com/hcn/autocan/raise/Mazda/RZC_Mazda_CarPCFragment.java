package com.hcn.autocan.raise.Mazda;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.math.BigDecimal;

/**
 * Created by lwl
 * Date: 2020/6/3
 * Description:
 */
public class RZC_Mazda_CarPCFragment extends BaseFragment implements View.OnClickListener,
		AdapterView.OnItemSelectedListener{

	TextView tvReserveYear, tvReserveMonth, tvReserveDate;
	Button btnAddYear,btnAddDate,btnAddMonth,
			btnSubYear,btnSubDate,btnSubMonth,btndistanceOk;
	Spinner sp1, sp2;
	EditText tv_distance;

	RaiseMazdaCX5Decoder mDecoder;
	Mazda_CanbusData mCanbusData;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.raise_mazda_mile_frag;
	}

	@Override
	protected void initView() {
		if (mActivity.getCanService()!=null) {
			mDecoder = (RaiseMazdaCX5Decoder)mActivity.getCanService().getBaseDecorder();
			mCanbusData = (Mazda_CanbusData) mDecoder.getCanbusData();
		}
		tv_distance = (EditText) findViewById(R.id.service_distance);
		tvReserveYear = (TextView) findViewById(R.id.service_year);
		tvReserveMonth = (TextView) findViewById(R.id.service_month);
		tvReserveDate = (TextView) findViewById(R.id.service_date);
		btnAddYear = (Button) findViewById(R.id.add_service_year);
		btnAddMonth = (Button) findViewById(R.id.add_service_month);
		btnAddDate = (Button) findViewById(R.id.add_service_date);
		btnSubYear = (Button) findViewById(R.id.sub_service_year);
		btnSubMonth = (Button) findViewById(R.id.sub_service_month);
		btnSubDate = (Button) findViewById(R.id.sub_service_date);
		btndistanceOk = (Button) findViewById(R.id.service_distance_ok);
		btnAddYear.setOnClickListener(this);
		btnAddMonth.setOnClickListener(this);
		btnAddDate.setOnClickListener(this);
		btnSubYear.setOnClickListener(this);
		btnSubMonth.setOnClickListener(this);
		btnSubDate.setOnClickListener(this);
		btndistanceOk.setOnClickListener(this);
		sp1 = (Spinner) findViewById(R.id.sp_service_menu);
		sp2 = (Spinner) findViewById(R.id.sp_service_reset);
		sp1.setOnItemSelectedListener(this);
		sp2.setOnItemSelectedListener(this);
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
		tv_distance.setText(mCanbusData.service_distance+"");
		tvReserveYear.setText(mCanbusData.service_year+2018+"");
		tvReserveMonth.setText(mCanbusData.service_month+"");
		tvReserveDate.setText(mCanbusData.service_date+"");
		if(mCanbusData.ismenu3) {
			sp1.setSelection(2);
			sp2.setEnabled(true);
		}else {
			sp1.setSelection(mCanbusData.service_menu);
			sp2.setEnabled(false);
		}
		sp2.setSelection(mCanbusData.service_reset);
		if(mCanbusData.service_menu == 0) {
            tv_distance.setEnabled(false);
            btndistanceOk.setEnabled(false);
            btnAddYear.setEnabled(false);
            btnAddMonth.setEnabled(false);
            btnAddDate.setEnabled(false);
            btnSubYear.setEnabled(false);
            btnSubMonth.setEnabled(false);
            btnSubDate.setEnabled(false);
		}else {
            tv_distance.setEnabled(true);
			btndistanceOk.setEnabled(true);
			btnAddYear.setEnabled(true);
			btnAddMonth.setEnabled(true);
			btnAddDate.setEnabled(true);
			btnSubYear.setEnabled(true);
			btnSubMonth.setEnabled(true);
			btnSubDate.setEnabled(true);
		}
	}

	@Override
	public void onClick(View v) {
		switch (v.getId()) {
			case R.id.add_service_year:
				if(mCanbusData.service_year < 255){
					mCanbusData.service_year++;
					tvReserveYear.setText(mCanbusData.service_year+2018+"");
					sendReserveCmd();
				}
				break;
			case R.id.sub_service_year:
				if(mCanbusData.service_year > 0){
					mCanbusData.service_year--;
					tvReserveYear.setText(mCanbusData.service_year+2018+"");
					sendReserveCmd();
				}
				break;
			case R.id.add_service_month:
				if(mCanbusData.service_month < 12){
					mCanbusData.service_month++;
					tvReserveMonth.setText(mCanbusData.service_month+"");
					sendReserveCmd();
				}
				break;
			case R.id.sub_service_month:
				if(mCanbusData.service_month > 1){
					mCanbusData.service_month--;
					tvReserveMonth.setText(mCanbusData.service_month+"");
					sendReserveCmd();
				}
				break;
			case R.id.add_service_date:
				if(mCanbusData.service_date < 31){
					mCanbusData.service_date++;
					tvReserveDate.setText(mCanbusData.service_date+"");
					sendReserveCmd();
				}
				break;
			case R.id.sub_service_date:
				if(mCanbusData.service_date > 1){
					mCanbusData.service_date--;
					tvReserveDate.setText(mCanbusData.service_date+"");
					sendReserveCmd();
				}
				break;
			case R.id.service_distance_ok:
				String userMsg = tv_distance.getText().toString();
				if(userMsg == null){
					return;
				}
				try {
					BigDecimal temp = BigDecimal.valueOf(Double.valueOf(userMsg));
					int result = temp.intValue();
					if(result>=400 && result <=30000) {
						mCanbusData.service_distance = result;
						sendReserveCmd();
					}else{
						showToast();
					}
				}catch (Exception e){
					showToast();
				}
				break;
		}
	}

	private void showToast(){
		Toast.makeText(CanApp.GetInstance().getActivity(),getString(R.string.mazda_input_error),Toast.LENGTH_SHORT).show();
	}

	@Override
	public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
		switch(parent.getId()){
			case R.id.sp_service_menu:
				mCanbusData.service_menu = position;
				if(position == 2) {
					mCanbusData.ismenu3 = true;
				}else {
					mCanbusData.ismenu3 = false;
				}
				if(mCanbusData.service_menu >=0 && mCanbusData.service_menu<=2){
					sendReserveCmd();
				}
				break;
			case R.id.sp_service_reset:
				mCanbusData.service_reset = position;
				if(mCanbusData.service_reset >=0 && mCanbusData.service_reset<=1){
					sendReserveCmd();
				}
				break;
		}
	}

	@Override
	public void onNothingSelected(AdapterView<?> parent) {

	}

	//预约充电指令发送
	private void sendReserveCmd(){
		byte[] data = new byte[10];
		data[0] = (byte) 0x85;
		data[1] = 0x08;
		data[2] = (byte) mCanbusData.service_menu;
		data[3] = (byte) mCanbusData.service_year;
		data[4] = (byte) mCanbusData.service_month;
		data[5] = (byte) mCanbusData.service_date;
		data[6] = (byte) ((mCanbusData.service_distance >> 8)& 0xff);
		data[7] = (byte) (mCanbusData.service_distance & 0xff);
		data[8] = (byte) mCanbusData.service_reset;
		data[9] = 0x00;
		mDecoder.sendCmdToCan(data,data.length);
	}

}
