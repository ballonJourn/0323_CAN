package com.hcn.autocan.SimpleSoft.OpelGeneral;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;

public class OpelGeneralSetting extends BaseFragment implements OnTouchListener {
	private Button mButtonBC = null;
	private Button mButtonOK = null;
	private Button mButtonSetting = null;
	private Button mButtonTurner = null;
	private Button mButtonCD = null;
	private Button mButtonPre = null;
	private Button mButtonNext = null;
	private Button[] mButtonNum = null;

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mButtonBC = findViewById(R.id.Btn_BC);
		mButtonOK = findViewById(R.id.Btn_OK);
		mButtonSetting = findViewById(R.id.Btn_SETTING);
		mButtonTurner = findViewById(R.id.Btn_TUNER);
		mButtonCD = findViewById(R.id.Btn_CD);
		mButtonPre= findViewById(R.id.Btn_PRE);
		mButtonPre.setOnTouchListener(this);
		mButtonNext= findViewById(R.id.Btn_NEXT);
		mButtonNext.setOnTouchListener(this);
		mButtonNum = new Button[9];
		mButtonNum[0] = findViewById(R.id.Btn_NUM1);
		mButtonNum[1] = findViewById(R.id.Btn_NUM2);
		mButtonNum[2] = findViewById(R.id.Btn_NUM3);
		mButtonNum[3] = findViewById(R.id.Btn_NUM4);
		mButtonNum[4] = findViewById(R.id.Btn_NUM5);
		mButtonNum[5] = findViewById(R.id.Btn_NUM6);
		mButtonNum[6] = findViewById(R.id.Btn_NUM7);
		mButtonNum[7] = findViewById(R.id.Btn_NUM8);
		mButtonNum[8] = findViewById(R.id.Btn_NUM9);
		mButtonBC.setText("BC");
		mButtonBC.setOnTouchListener(this);
		mButtonOK.setText("OK");
		mButtonOK.setOnTouchListener(this);
		mButtonSetting.setText("SETTINGS");
		mButtonSetting.setOnTouchListener(this);
		mButtonTurner.setText("TURNER");
		mButtonTurner.setOnTouchListener(this);
		mButtonCD.setText("CD/MP3");
		mButtonCD.setOnTouchListener(this);
		for (int i = 0; i < mButtonNum.length; i++) {
			mButtonNum[i].setText(String.valueOf(i + 1));
			mButtonNum[i].setOnTouchListener(this);
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_MAZDA_GENERAL){
			mButtonBC.setText("CLOCK");
			mButtonOK.setText("SET");
			mButtonSetting.setVisibility(View.GONE);
			mButtonTurner.setVisibility(View.GONE);
			mButtonCD.setVisibility(View.GONE);
			mButtonPre.setVisibility(View.GONE);
			mButtonNext.setVisibility(View.GONE);
			for (int i = 0; i < mButtonNum.length; i++) {
				mButtonNum[i].setVisibility(View.GONE);
			}
		}else {
			mButtonSetting.setVisibility(View.VISIBLE);
			mButtonTurner.setVisibility(View.VISIBLE);
			mButtonCD.setVisibility(View.VISIBLE);
			mButtonPre.setVisibility(View.VISIBLE);
			mButtonNext.setVisibility(View.VISIBLE);
			for (int i = 0; i < mButtonNum.length; i++) {
				mButtonNum[i].setVisibility(View.VISIBLE);
			}
		}
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.opel_general_seting_fagment;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub

	}
	
	public void HandleKey(byte keyval,byte keystatus){
		if (mActivity.getCanService()==null) {
			return;
		}
		if (mActivity.getCanService().getBaseDecorder()==null) {
			return;
		}
		OpelGeneralDecorder mDecorder=(OpelGeneralDecorder)(mActivity.getCanService().getBaseDecorder());
		mDecorder.setBoardKeyVal(keyval);
		mDecorder.setBoardKeyStatus(keystatus);
	}
	
	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			switch (v.getId()) {
			case R.id.Btn_BC:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_MAZDA_GENERAL){
					HandleKey((byte)0x15,(byte)0x01);
				}else {
					HandleKey((byte)0x03,(byte)0x01);
				}
				break;
			case R.id.Btn_OK:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_MAZDA_GENERAL){
					HandleKey((byte)0x16,(byte)0x01);
				}else {
					HandleKey((byte)0x01,(byte)0x01);
				}

				break;
			case R.id.Btn_SETTING:
				HandleKey((byte)0x02,(byte)0x01);
				break;
			case R.id.Btn_TUNER:
				HandleKey((byte)0x06,(byte)0x01);
				break;
			case R.id.Btn_CD:
				HandleKey((byte)0x07,(byte)0x01);
				break;
			case R.id.Btn_PRE:
				HandleKey((byte)0x04,(byte)0x01);
				break;
			case R.id.Btn_NEXT:
				HandleKey((byte)0x05,(byte)0x01);
				break;
			case R.id.Btn_NUM1:
				HandleKey((byte)0x08,(byte)0x01);
				break;
			case R.id.Btn_NUM2:
				HandleKey((byte)0x09,(byte)0x01);
				break;
			case R.id.Btn_NUM3:
				HandleKey((byte)0x0a,(byte)0x01);
				break;
			case R.id.Btn_NUM4:
				HandleKey((byte)0x0b,(byte)0x01);
				break;
			case R.id.Btn_NUM5:
				HandleKey((byte)0x0c,(byte)0x01);
				break;
			case R.id.Btn_NUM6:
				HandleKey((byte)0x0d,(byte)0x01);
				break;
			case R.id.Btn_NUM7:
				HandleKey((byte)0x0e,(byte)0x01);
				break;
			case R.id.Btn_NUM8:
				HandleKey((byte)0x0f,(byte)0x01);
				break;
			case R.id.Btn_NUM9:
				HandleKey((byte)0x10,(byte)0x01);
				break;
			default:
				break;
			}
		} else if (event.getAction() == MotionEvent.ACTION_UP) {
			switch (v.getId()) {
			case R.id.Btn_BC:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_OK:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_SETTING:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_TUNER:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_CD:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_PRE:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NEXT:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM1:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM2:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM3:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM4:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM5:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM6:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM7:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM8:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			case R.id.Btn_NUM9:
				HandleKey((byte)0x00,(byte)0x01);
				break;
			default:
				break;
			}
		}
		return false;
	}

}
