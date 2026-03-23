package com.hcn.autocan.ui.selftest;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author:yuhaifeng
 * @Date:2020/7/15
 * @Description:奇瑞定制的空调自检程序，一共31个按键主要用于显示对应的错误码
 */
public class SelfTestFragment extends BaseFragment implements View.OnTouchListener {

	private CanDataBaseDecorder myDecoder;
	List<Button> mButtons = new ArrayList<>();
	SelfTestData mVBData;

	TextView tvTip;
	ScrollView svBtn;

	@Override
	protected int setLayoutResouceId() {
		myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
		return R.layout.layout_air_self_test;
	}

	@Override
	protected void initView() {

		tvTip = (TextView)findViewById(R.id.tv_self_test);
		svBtn = (ScrollView)findViewById(R.id.sv_btn);

		mButtons.add((Button) findViewById(R.id.button1));
		mButtons.add((Button) findViewById(R.id.button2));
		mButtons.add((Button) findViewById(R.id.button3));
		mButtons.add((Button) findViewById(R.id.button4));
		mButtons.add((Button) findViewById(R.id.button5));
		mButtons.add((Button) findViewById(R.id.button6));
		mButtons.add((Button) findViewById(R.id.button7));
		mButtons.add((Button) findViewById(R.id.button8));
		mButtons.add((Button) findViewById(R.id.button9));
		mButtons.add((Button) findViewById(R.id.button10));

		mButtons.add((Button) findViewById(R.id.button11));
		mButtons.add((Button) findViewById(R.id.button12));
		mButtons.add((Button) findViewById(R.id.button13));
		mButtons.add((Button) findViewById(R.id.button14));
		mButtons.add((Button) findViewById(R.id.button15));
		mButtons.add((Button) findViewById(R.id.button16));
		mButtons.add((Button) findViewById(R.id.button17));
		mButtons.add((Button) findViewById(R.id.button18));
		mButtons.add((Button) findViewById(R.id.button19));
		mButtons.add((Button) findViewById(R.id.button20));

		mButtons.add((Button) findViewById(R.id.button21));
		mButtons.add((Button) findViewById(R.id.button22));
		mButtons.add((Button) findViewById(R.id.button23));
		mButtons.add((Button) findViewById(R.id.button24));
		mButtons.add((Button) findViewById(R.id.button25));
		mButtons.add((Button) findViewById(R.id.button26));
		mButtons.add((Button) findViewById(R.id.button27));
		mButtons.add((Button) findViewById(R.id.button28));
		mButtons.add((Button) findViewById(R.id.button29));
		mButtons.add((Button) findViewById(R.id.button30));
		mButtons.add((Button) findViewById(R.id.button31));

		for(int i=0; i<mButtons.size(); i++){
			if(mButtons.get(i) != null) {
				mButtons.get(i).setOnTouchListener(this);
				mButtons.get(i).setVisibility(View.GONE);
			}
		}
		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanSelfTest){
			updateUI();
		}
	}

	private void updateUI(){

		mVBData = myDecoder.getAirSelfTest();
		if(mVBData == null || mVBData.buttonText == null || mVBData.hasButton == null) return;

		/**
		 * 自检中或者是自检结束了但是没有错误码返回的情况下显示
		 */
		if(mVBData.isSelfTest || (!mVBData.isSelfTest && mVBData.buttonText.size() == 0)) {
			tvTip.setVisibility(View.VISIBLE);
			svBtn.setVisibility(View.GONE);

			if(mVBData.isSelfTest) {
				tvTip.setText(getText(R.string.str_air_self_check));
			}else {
				tvTip.setText(getText(R.string.str_self_test_completed));
			}
		}else {
			tvTip.setVisibility(View.GONE);
			svBtn.setVisibility(View.VISIBLE);

			if(mVBData.buttonText.size() <= mButtons.size()) {
				for (int i = 0; i < mVBData.buttonText.size(); i++) {
					mButtons.get(i).setText(mVBData.buttonText.get(i));
				}
			}
			if(mVBData.hasButton.size() <= mButtons.size()) {
				for (int i = 0; i < mVBData.hasButton.size(); i++) {
					if(mVBData.hasButton.get(i)){
						mButtons.get(i).setVisibility(View.VISIBLE);
					}else{
						mButtons.get(i).setVisibility(View.GONE);
					}
				}
			}
		}
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		myDecoder.onTouchVirtualButton(v, event);
		return false;
	}
}
