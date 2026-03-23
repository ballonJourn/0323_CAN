package com.hcn.autocan.hiworld.ford;

import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.layout.CustomProgress;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class FordChairSettingFragment extends BaseFragment implements View.OnClickListener{

	private TextView tvMassage;
	private TextView tvAdjust;
	private TextView tvDriver;
	private TextView tvCopilot;
	//private TextView tvDriverMassage;
	//private TextView tvCopilotMassage;
	private ImageView ivBack,ivBottom;
	private ImageView ivHigh,ivMiddle,ivDown,ivCBack,ivCBottom;
	private Button btnHighAdd, btnMiddleAdd, btnLowAdd,btnBackAdd,btnBottomAdd;
	private Button btnHighSub, btnMiddleSub, btnLowSub,btnBackSub,btnBottomSub;

	private Button btnBackClose, btnBackLow, btnBackHigh;
	private Button btnBottomClose, btnBottomLow, btnBottomHigh;

	CustomProgress pgHigh,pgMiddle,pgLow,pgBack,pgBottom;

	private HWCanBusData_ford mCanbusData;
	private ConstraintLayout lyAdjust,lyMassage;

	private int choiceFlag = 0; //0 为主座椅 1 为副驾驶

	private int maxValue = 10;//最大格数

	public int type_high = 1;
	public int type_middle = 2;
	public int type_low = 3;
	public int type_back = 4;
	public int type_bottom = 5;
	public int mLastType = 0;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.ly_chair_setting;
	}

	@Override
	protected void initView() {
		if(mActivity.getCanService() != null){
			mCanbusData = (HWCanBusData_ford) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		tvMassage = (TextView) findViewById(R.id.tv_massage);
		tvAdjust = (TextView) findViewById(R.id.tv_adjust);
		tvDriver = (TextView) findViewById(R.id.tv_driver);
		tvCopilot = (TextView) findViewById(R.id.tv_copilot);
		ivHigh = (ImageView) findViewById(R.id.iv_High);
		ivMiddle = (ImageView) findViewById(R.id.iv_Middle);
		ivDown = (ImageView) findViewById(R.id.iv_Down);
		ivCBack=(ImageView)findViewById(R.id.iv_cBack);
		ivCBottom=(ImageView)findViewById(R.id.iv_cBottom);
		btnHighAdd = (Button) findViewById(R.id.btn_high_add);
		btnMiddleAdd = (Button) findViewById(R.id.btn_middle_add);
		btnLowAdd = (Button) findViewById(R.id.btn_low_add);
		btnBackAdd=(Button) findViewById(R.id.btn_back_add);
		btnBottomAdd=(Button) findViewById(R.id.btn_bottom_add);
		btnHighSub = (Button) findViewById(R.id.btn_high_down);
		btnMiddleSub = (Button) findViewById(R.id.btn_middle_down);
		btnLowSub = (Button) findViewById(R.id.btn_low_down);
		btnBackSub=(Button) findViewById(R.id.btn_back_down);
		btnBottomSub=(Button) findViewById(R.id.btn_bottom_down);
		pgHigh = (CustomProgress) findViewById(R.id.pg_high);
		pgMiddle = (CustomProgress) findViewById(R.id.pg_middle);
		pgLow = (CustomProgress) findViewById(R.id.pg_low);
		pgBack= (CustomProgress) findViewById(R.id.pg_back);
		pgBottom= (CustomProgress) findViewById(R.id.pg_bottom);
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
		pgBack.setValue(10,mCanbusData.driverBack);
		pgBottom.setValue(10,mCanbusData.driverBottom);

		tvDriver.setOnClickListener(this);
		tvCopilot.setOnClickListener(this);

		btnHighAdd.setOnClickListener(this);
		btnMiddleAdd.setOnClickListener(this);
		btnLowAdd.setOnClickListener(this);
		btnBackAdd.setOnClickListener(this);
		btnBottomAdd.setOnClickListener(this);

		btnHighSub.setOnClickListener(this);
		btnMiddleSub.setOnClickListener(this);
		btnLowSub.setOnClickListener(this);
		btnBackSub.setOnClickListener(this);
		btnBottomSub.setOnClickListener(this);

		ivHigh.setOnClickListener(this);
		ivMiddle.setOnClickListener(this);
		ivDown.setOnClickListener(this);
		ivCBack.setOnClickListener(this);
		ivCBottom.setOnClickListener(this);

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
		if (mCanbusData.backAndBottomVisible==0){
			setBackInvisible();
		}
	}

	public void setBackInvisible(){
		ivCBack.setVisibility(View.GONE);
		ivCBottom.setVisibility(View.GONE);
		btnBottomAdd.setVisibility(View.GONE);
		btnBottomSub.setVisibility(View.GONE);
		btnBackAdd.setVisibility(View.GONE);
		btnBackSub.setVisibility(View.GONE);
		pgBack.setVisibility(View.GONE);
		pgBottom.setVisibility(View.GONE);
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
			case R.id.btn_back_add:
				setType(type_back, 1);
				break;
			case R.id.btn_bottom_add:
				setType(type_bottom, 1);
				break;
			case R.id.btn_high_down:
				setType(type_high, 0);
				break;
			case R.id.btn_middle_down:
				setType(type_middle, 0);
				break;
			case R.id.btn_low_down:
				setType(type_low, 0);
				break;
			case R.id.btn_back_down:
				setType(type_back, 0);
				break;
			case R.id.btn_bottom_down:
				setType(type_bottom, 0);
				break;
			case R.id.iv_High:
				setType(type_high, 2);
				break;
			case R.id.iv_Middle:
				setType(type_middle, 2);
				break;
			case R.id.iv_Down:
				setType(type_low, 2);
				break;
			case R.id.tv_adjust:
				sendMassageCmd(nLastMessageType,0xff);
				tvAdjust.setTextColor(Color.BLUE);
				tvMassage.setTextColor(Color.WHITE);
				lyAdjust.setVisibility(View.VISIBLE);
				lyMassage.setVisibility(View.GONE);
				break;
			case R.id.tv_massage:
				setType(mLastType, 2);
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
				sendMassageCmd(0, 0xff);
				break;
			case R.id.iv_massage_bottom:
				sendMassageCmd(1, 0xff);
				break;
		}
	}

	public int nLastMessageType = 0;
	private void sendMassageCmd(int type, int value){

		byte[] data = new byte[6];
		data[0] = (byte) 0x04;
		data[1] = (byte) 0x6F;
		nLastMessageType = type;
		if(choiceFlag == 1){
			if(type == 0) {
				data[2] = 0x11;
			}else {
				data[2] = 0x12;
			}
		}else {
			if(type == 0) {
				data[2] = 0x0B;
			}else {
				data[2] = 0x0C;
			}
		}

		data[3] = (byte) value;

		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
	}

	private void setType(int type, int flag){

		byte[] data = new byte[6];
		data[0] = (byte) 0x04;
		data[1] = (byte) 0x6F;

		mLastType = type;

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
		}else if (type == type_back){
			initPg();
			pgBack.setFlag(1);
			ivCBack.setImageResource(R.drawable.massage_back_n);
		}else if (type == type_bottom){
			initPg();
			pgBottom.setFlag(1);
			ivCBottom.setImageResource(R.drawable.massage_bottom_n);
		}

		if(choiceFlag == 0){
			if(type == type_high ){
				data[2] = (byte) 0x0A;
				data[3] = (byte) (0xF0 + flag);
			}else if(type == type_middle){
				data[2] = (byte) 0x09;
				data[3] = (byte) (0xF0 + flag);
			}else if(type == type_low){
				data[2] = (byte) 0x08;
				data[3] = (byte) (0xF0 + flag);
			}else if (type==type_back){
				data[2] = (byte) 0x18;
				data[3] = (byte) (0xF0 + flag);
			}else if(type==type_bottom){
				data[2] = (byte) 0x19;
				data[3] = (byte) (0xF0 + flag);
			}
		}else {
			if(type == type_high ){
				data[2] = (byte) 0x10;
				data[3] = (byte) (0xF0 + flag);
			}else if(type == type_middle){
				data[2] = (byte) 0x0F;
				data[3] = (byte) (0xF0 + flag);
			}else if(type == type_low){
				data[2] = (byte) 0x0E;
				data[3] = (byte) (0xF0 + flag);
			}else if (type==type_back){
				data[2] = (byte) 0x1A;
				data[3] = (byte) (0xF0 + flag);
			}else if(type==type_bottom){
				data[2] = (byte) 0x1B;
				data[3] = (byte) (0xF0 + flag);
			}
		}

		if(flag == 2){
			data[3] = (byte) 0xff;
		}

		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
	}

	private void initPg(){
		pgHigh.setFlag(0);
		pgLow.setFlag(0);
		pgMiddle.setFlag(0);
		pgBack.setFlag(0);
		pgBottom.setFlag(0);

		ivHigh.setImageResource(R.drawable.massage_up_p);
		ivMiddle.setImageResource(R.drawable.massage_middle_p);
		ivDown.setImageResource(R.drawable.massage_down_p);
		ivCBack.setImageResource(R.drawable.massage_back_p);
		ivCBottom.setImageResource(R.drawable.massage_bottom_p);
	}

	private void updateUI() {
		if(choiceFlag == 0){
			pgHigh.setValue(maxValue, mCanbusData.driverH);
			pgMiddle.setValue(maxValue, mCanbusData.driverM);
			pgLow.setValue(maxValue, mCanbusData.driverL);
			pgBack.setValue(maxValue, mCanbusData.driverBack);
			pgBottom.setValue(maxValue, mCanbusData.driverBottom);
		}else {
			pgHigh.setValue(maxValue, mCanbusData.copilotH);
			pgMiddle.setValue(maxValue, mCanbusData.copilotM);
			pgLow.setValue(maxValue, mCanbusData.copilotL);
			pgBack.setValue(maxValue, mCanbusData.copilotBack);
			pgBottom.setValue(maxValue, mCanbusData.copilotBottom);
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
