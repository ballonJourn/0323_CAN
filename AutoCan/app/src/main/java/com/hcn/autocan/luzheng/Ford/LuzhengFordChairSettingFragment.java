package com.hcn.autocan.luzheng.Ford;

import android.graphics.Color;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.autocan.View.layout.CustomProgress;
import com.hcn.autocan.raise.Ford.CanData_Raise_Ford;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class LuzhengFordChairSettingFragment extends BaseFragment implements View.OnClickListener{

	private TextView tvMassage;
	private TextView tvAdjust;
	private TextView tvDriver;
	private TextView tvCopilot;
	private ImageView ivBack,ivBottom;
	private ImageView ivHigh,ivMiddle,ivDown;
	private Button btnHighAdd, btnMiddleAdd, btnLowAdd;
	private Button btnHighSub, btnMiddleSub, btnLowSub;

	private Button btnBackClose, btnBackLow, btnBackHigh;
	private Button btnBottomClose, btnBottomLow, btnBottomHigh;

	CustomProgress pgHigh,pgMiddle,pgLow;

	private CanData_Luzheng_Ford mCanbusData;
	private ConstraintLayout lyAdjust,lyMassage;

	private int choiceFlag = 0; //0 为主座椅 1 为副驾驶

	private int maxValue = 10;//最大格数

	public int type_high = 1;
	public int type_middle = 2;
	public int type_low = 3;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.ly_chair_setting;
	}

	@Override
	protected void initView() {
		if(mActivity.getCanService() != null){
			mCanbusData = (CanData_Luzheng_Ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		tvMassage = (TextView) findViewById(R.id.tv_massage);
		tvAdjust = (TextView) findViewById(R.id.tv_adjust);
		tvDriver = (TextView) findViewById(R.id.tv_driver);
		tvCopilot = (TextView) findViewById(R.id.tv_copilot);
		ivHigh = (ImageView) findViewById(R.id.iv_High);
		ivMiddle = (ImageView) findViewById(R.id.iv_Middle);
		ivDown = (ImageView) findViewById(R.id.iv_Down);
		btnHighAdd = (Button) findViewById(R.id.btn_high_add);
		btnMiddleAdd = (Button) findViewById(R.id.btn_middle_add);
		btnLowAdd = (Button) findViewById(R.id.btn_low_add);
		btnHighSub = (Button) findViewById(R.id.btn_high_down);
		btnMiddleSub = (Button) findViewById(R.id.btn_middle_down);
		btnLowSub = (Button) findViewById(R.id.btn_low_down);
		pgHigh = (CustomProgress) findViewById(R.id.pg_high);
		pgMiddle = (CustomProgress) findViewById(R.id.pg_middle);
		pgLow = (CustomProgress) findViewById(R.id.pg_low);
		lyAdjust = (ConstraintLayout)findViewById(R.id.layout_adjust);
		lyMassage = (ConstraintLayout)findViewById(R.id.layout_massage);
		btnBackClose = (Button)findViewById(R.id.btn_close_back);
		btnBackLow = (Button)findViewById(R.id.btn_low_back);
		btnBackHigh = (Button)findViewById(R.id.btn_high_back);

		btnBottomClose = (Button)findViewById(R.id.btn_close_bottom);
		btnBottomLow = (Button)findViewById(R.id.btn_low_bottom);
		btnBottomHigh = (Button)findViewById(R.id.btn_high_bottom);

		ivBack = (ImageView) findViewById(R.id.iv_massage_back);
		ivBottom = (ImageView) findViewById(R.id.iv_massage_bottom);

		btnBackClose.setTextColor(Color.BLUE);
		btnBottomClose.setTextColor(Color.BLUE);

		pgHigh.setValue(10,mCanbusData.driverH);
		pgMiddle.setValue(10,mCanbusData.driverM);
		pgLow.setValue(10,mCanbusData.driverL);

		tvDriver.setOnClickListener(this);
		tvCopilot.setOnClickListener(this);

		btnHighAdd.setOnClickListener(this);
		btnMiddleAdd.setOnClickListener(this);
		btnLowAdd.setOnClickListener(this);

		btnHighSub.setOnClickListener(this);
		btnMiddleSub.setOnClickListener(this);
		btnLowSub.setOnClickListener(this);

		ivHigh.setOnClickListener(this);
		ivMiddle.setOnClickListener(this);
		ivDown.setOnClickListener(this);

		tvAdjust.setOnClickListener(this);
		tvMassage.setOnClickListener(this);

		tvAdjust.setTextColor(Color.BLUE);

		lyAdjust.setVisibility(View.VISIBLE);
		lyMassage.setVisibility(View.GONE);

		btnBackClose.setOnClickListener(this);
		btnBackLow.setOnClickListener(this);
		btnBackHigh.setOnClickListener(this);
		btnBottomClose.setOnClickListener(this);
		btnBottomLow.setOnClickListener(this);
		btnBottomHigh.setOnClickListener(this);

		ivBack.setOnClickListener(this);
		ivBottom.setOnClickListener(this);

		tvDriver.setTextColor(Color.BLUE);

		choiceFlag = 0;
		initPg();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if (type == CanBaseData.CanSeatMassage) {
			updateUI();
		}
	}

	@Override
	public void onClick(View view) {
		switch (view.getId()){
			case R.id.tv_driver:
				choiceFlag = 0;
				tvDriver.setTextColor(Color.BLUE);
				tvCopilot.setTextColor(Color.WHITE);
				updateUI();
				break;
			case R.id.tv_copilot:
				choiceFlag = 1;
				tvDriver.setTextColor(Color.WHITE);
				tvCopilot.setTextColor(Color.BLUE);
				updateUI();
				break;
			case R.id.btn_high_add:
				setType(type_high, 1);
				break;
			case R.id.btn_middle_add:
				setType(type_middle, 1);
				break;
			case R.id.btn_low_add:
				setType(type_low, 1);
				break;
			case R.id.btn_high_down:
				setType(type_high, 2);
				break;
			case R.id.btn_middle_down:
				setType(type_middle, 2);
				break;
			case R.id.btn_low_down:
				setType(type_low, 2);
				break;
			case R.id.iv_High:
				setType(type_high, 0);
				break;
			case R.id.iv_Middle:
				setType(type_middle, 0);
				break;
			case R.id.iv_Down:
				setType(type_low, 0);
				break;
			case R.id.tv_adjust:
				sendFunctionCmd(0);
				tvAdjust.setTextColor(Color.BLUE);
				tvMassage.setTextColor(Color.WHITE);
				lyAdjust.setVisibility(View.VISIBLE);
				lyMassage.setVisibility(View.GONE);
				break;
			case R.id.tv_massage:
				sendFunctionCmd(1);
				tvAdjust.setTextColor(Color.WHITE);
				tvMassage.setTextColor(Color.BLUE);
				lyAdjust.setVisibility(View.GONE);
				lyMassage.setVisibility(View.VISIBLE);
				break;
			case R.id.btn_close_back:
				sendMassageCmd(0, 0);
				break;
			case R.id.btn_low_back:
				sendMassageCmd(0, 1);
				break;
			case R.id.btn_high_back:
				sendMassageCmd(0, 2);
				break;
			case R.id.btn_close_bottom:
				sendMassageCmd(1, 0);
				break;
			case R.id.btn_low_bottom:
				sendMassageCmd(1, 1);
				break;
			case R.id.btn_high_bottom:
				sendMassageCmd(1, 2);
				break;
			case R.id.iv_massage_back:
				sendMassageCmd(0, 0x00);
				break;
			case R.id.iv_massage_bottom:
				sendMassageCmd(1, 0x00);
				break;
		}
	}

	private void sendFunctionCmd(int type){
		byte[] data = new byte[5];
		data[0] = (byte) 0xC6;
		data[1] = (byte) 0x03;
		data[2] = (byte) 0xA7;

		if(choiceFlag == 0){
			data[3] = 0x0A;
		}else {
			data[3] = 0x0B;
		}

		if(type == 0){
			data[4] = 0x01;
		}else {
			data[4] = 0x02;
		}

		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
	}

	private void sendMassageCmd(int type, int value){

		byte[] data = new byte[4];
		data[0] = (byte) 0xC4;
		data[1] = (byte) 0x02;
		if(choiceFlag == 1){
			if(type == 0) {
				data[2] = 0x08;
			}else {
				data[2] = 0x09;
			}
		}else {
			if(type == 0) {
				data[2] = 0x06;
			}else {
				data[2] = 0x07;
			}
		}

		data[3] = (byte) value;

		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
	}

	private void setType(int type, int flag){

		byte[] data = new byte[4];
		data[0] = (byte) 0xC4;
		data[1] = (byte) 0x02;
		data[2] = (byte) 0xA7;

		if(type == type_high){
			initPg();
			pgHigh.setFlag(1);
			ivHigh.setImageResource(R.drawable.massage_up_n);
		}else if(type == type_middle){
			initPg();
			pgMiddle.setFlag(1);
			ivMiddle.setImageResource(R.drawable.massage_middle_n);
		}else if(type == type_low){
			initPg();
			pgLow.setFlag(1);
			ivDown.setImageResource(R.drawable.massage_down_n);
		}

		if(choiceFlag == 0){
			if(type == type_high ){
				data[2] = (byte) 0x00;
			}else if(type == type_middle){
				data[2] = (byte) 0x01;
			}else if(type == type_low){
				data[2] = (byte) 0x02;
			}
		}else {
			if(type == type_high ){
				data[2] = (byte) 0x03;
			}else if(type == type_middle){
				data[2] = (byte) 0x04;
			}else if(type == type_low){
				data[2] = (byte) 0x05;
			}
		}

		if(flag == 2){
			data[3] = (byte) 0x00;
		}else {
			data[3] = (byte) 0x01;
		}

		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
	}

	private void initPg(){
		pgHigh.setFlag(0);
		pgLow.setFlag(0);
		pgMiddle.setFlag(0);

		ivHigh.setImageResource(R.drawable.massage_up_p);
		ivMiddle.setImageResource(R.drawable.massage_middle_p);
		ivDown.setImageResource(R.drawable.massage_down_p);
	}

	private void updateUI() {
		if(choiceFlag == 0){
			pgHigh.setValue(maxValue, mCanbusData.driverH);
			pgMiddle.setValue(maxValue, mCanbusData.driverM);
			pgLow.setValue(maxValue, mCanbusData.driverL);
		}else {
			pgHigh.setValue(maxValue, mCanbusData.copilotH);
			pgMiddle.setValue(maxValue, mCanbusData.copilotM);
			pgLow.setValue(maxValue, mCanbusData.copilotL);
		}

		initBtn();
		if(choiceFlag == 0){
			if(mCanbusData.driverBackStatus == 0){
				btnBackClose.setTextColor(Color.BLUE);
			}else if(mCanbusData.driverBackStatus == 1){
				ivBack.setImageResource(R.drawable.massage_back_n);
				btnBackLow.setTextColor(Color.BLUE);
			}else if(mCanbusData.driverBackStatus == 2){
				ivBack.setImageResource(R.drawable.massage_back_n);
				btnBackHigh.setTextColor(Color.BLUE);
			}

			if(mCanbusData.driverLowStatus == 0){
				btnBottomClose.setTextColor(Color.BLUE);
			}else if(mCanbusData.driverLowStatus == 1){
				ivBottom.setImageResource(R.drawable.massage_bottom_n);
				btnBottomLow.setTextColor(Color.BLUE);
			}else if(mCanbusData.driverLowStatus == 2){
				ivBottom.setImageResource(R.drawable.massage_bottom_n);
				btnBottomHigh.setTextColor(Color.BLUE);
			}
		}else{
			if(mCanbusData.copilotBackStatus == 0){
				btnBackClose.setTextColor(Color.BLUE);
			}else if(mCanbusData.copilotBackStatus == 1){
				ivBack.setImageResource(R.drawable.massage_back_n);
				btnBackLow.setTextColor(Color.BLUE);
			}else if(mCanbusData.copilotBackStatus == 2){
				ivBack.setImageResource(R.drawable.massage_back_n);
				btnBackHigh.setTextColor(Color.BLUE);
			}

			if(mCanbusData.copilotLowStatus == 0){
				btnBottomClose.setTextColor(Color.BLUE);
			}else if(mCanbusData.copilotLowStatus == 1){
				ivBottom.setImageResource(R.drawable.massage_bottom_n);
				btnBottomLow.setTextColor(Color.BLUE);
			}else if(mCanbusData.copilotLowStatus == 2){
				ivBottom.setImageResource(R.drawable.massage_bottom_n);
				btnBottomHigh.setTextColor(Color.BLUE);
			}
		}
	}

	private void initBtn(){
		ivBack.setImageResource(R.drawable.massage_back_p);
		btnBackClose.setTextColor(Color.BLACK);
		btnBackLow.setTextColor(Color.BLACK);
		btnBackHigh.setTextColor(Color.BLACK);

		ivBottom.setImageResource(R.drawable.massage_bottom_p);
		btnBottomClose.setTextColor(Color.BLACK);
		btnBottomLow.setTextColor(Color.BLACK);
		btnBottomHigh.setTextColor(Color.BLACK);
	}
}
