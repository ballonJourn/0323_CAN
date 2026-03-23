package com.hcn.autocan.dogen.kia;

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
 * Date: 2020/10/30
 * Description:
 */
public class DogenKiaBluelinkFragment extends BaseFragment implements View.OnClickListener {

	DogenKiaCanData mCanBaseData;

	TextView tvShow, tvPhonetime, tvDesName, tvDesAddress, tvDesTel, tvState;
	Button askState, askNavi, switchAudio, offCall;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_dogen_kia_bluelink;
	}

	@Override
	protected void initView() {
		tvShow = (TextView)findViewById(R.id.tv_1);
		tvPhonetime = (TextView)findViewById(R.id.phone_time);
		tvDesName = (TextView)findViewById(R.id.des_name);
		tvDesAddress = (TextView)findViewById(R.id.des_address);
		tvDesTel = (TextView)findViewById(R.id.des_tel);
		tvState = (TextView)findViewById(R.id.bluelink_state);
		//
		askState = (Button)findViewById(R.id.button1);
		askState.setOnClickListener(this);
		askNavi = (Button)findViewById(R.id.button2);
		askNavi.setOnClickListener(this);
		switchAudio = (Button)findViewById(R.id.button3);
		switchAudio.setOnClickListener(this);
		offCall = (Button)findViewById(R.id.button4);
		offCall.setOnClickListener(this);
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

	private boolean bluelinkAudio = false;
	@Override
	public void onClick(View v) {
		switch (v.getId()){
			case R.id.button1://请求状态
				sendCmd("C8020100");
				break;
			case R.id.button2://请求导航信息
				sendCmd("C8020200");
				break;
			case R.id.button3://切换音频
				if(bluelinkAudio){
					sendCmd("C8020300");
					bluelinkAudio = false;
					switchAudio.setBackgroundResource(R.drawable.air_btn_bg);
				}else{
					sendCmd("C8020301");
					bluelinkAudio = true;
					switchAudio.setBackgroundResource(R.drawable.air_btn_bg_1);
				}
				break;
			case R.id.button4://挂断通话
				sendCmd("C8020400");
				break;
		}
	}

	private void updateUI(){
		if(mCanBaseData == null){
			mCanBaseData = (DogenKiaCanData) CanApp.GetInstance()
					.getCanService().getBaseDecorder().getCanbusData();
		}
		tvShow.setText(mCanBaseData.showInfo);
		tvPhonetime.setText(mCanBaseData.phoneTime);
		tvDesName.setText(mCanBaseData.desName);
		tvDesAddress.setText(mCanBaseData.desAddress);
		tvDesTel.setText(mCanBaseData.desTel);
		tvState.setText(mCanBaseData.bluelinkState);
	}

	private void sendCmd(String cmd){
		CanApp.GetInstance().getCanService().getBaseDecorder().sendStringCmd(cmd);
	}

}
