package com.hcn.autocan.ui.virtual_button;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by xieyuguang
 * Date: 2020/7/15
 * Description:
 * 用于控制原车的虚拟按键界面，目前15个按键，可自己扩展
 */
public class VirtualButtonFragment extends BaseFragment implements View.OnTouchListener {

	private CanDataBaseDecorder myDecoder;
	List<Button> mButtons = new ArrayList<>();
	VirtualButtonData mVBData;

	@Override
	protected int setLayoutResouceId() {
		myDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
		return R.layout.layout_virtual_button;
	}

	@Override
	protected void initView() {
		mButtons.add((Button) findViewById(R.id.button1));
		mButtons.add((Button) findViewById(R.id.button2));
		mButtons.add((Button) findViewById(R.id.button3));
		mButtons.add((Button) findViewById(R.id.button4));
		mButtons.add((Button) findViewById(R.id.button5));
		mButtons.add((Button) findViewById(R.id.button6));
		mButtons.add((Button) findViewById(R.id.button7));
		mButtons.add((Button) findViewById(R.id.button8));
		mButtons.add((Button) findViewById(R.id.button9));
		mButtons.add((Button) findViewById(R.id.buttonA));
		mButtons.add((Button) findViewById(R.id.buttonB));
		mButtons.add((Button) findViewById(R.id.buttonC));
		mButtons.add((Button) findViewById(R.id.buttonD));
		mButtons.add((Button) findViewById(R.id.buttonE));
		mButtons.add((Button) findViewById(R.id.buttonF));
		mButtons.add((Button) findViewById(R.id.button10));
		mButtons.add((Button) findViewById(R.id.button11));
		mButtons.add((Button) findViewById(R.id.button12));
		mButtons.add((Button) findViewById(R.id.button13));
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
		if(type == CanBaseData.CanSetUIType2){
			updateUI();
		}
	}

	private void updateUI(){
		mVBData = myDecoder.getVirtualButtonData();
		if(mVBData == null || mVBData.buttonText == null || mVBData.hasButton == null) return;
		//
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

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (!hidden){
			updateUI();
		}
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		myDecoder.onTouchVirtualButton(v, event);
		return false;
	}
}
