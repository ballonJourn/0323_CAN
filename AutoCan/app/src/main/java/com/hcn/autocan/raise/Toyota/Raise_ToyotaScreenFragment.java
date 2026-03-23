package com.hcn.autocan.raise.Toyota;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Raise_ToyotaScreenFragment extends BaseFragment implements
		OnClickListener {

	private Button power, lock;
	private Button stop, play_pause, rear, eq,fastBack,fastForward,menu,up,down,left,right,enter;

	private TextView screen_status, screen_media_status;

	private CanbusData_Raise_Toyota mDataCrown = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.raise_crown_screen_layout;
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);

	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();

		if (mActivity.getCanService() != null) {
			mDataCrown = (CanbusData_Raise_Toyota) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
	}

	@Override
	protected void setListener() {
		super.setListener();

		power.setOnClickListener(this);
		lock.setOnClickListener(this);
		stop.setOnClickListener(this);
		play_pause.setOnClickListener(this);
		rear.setOnClickListener(this);
		eq.setOnClickListener(this);
		fastBack.setOnClickListener(this);
		fastForward.setOnClickListener(this);
		menu.setOnClickListener(this);
		up.setOnClickListener(this);
		down.setOnClickListener(this);
		left.setOnClickListener(this);
		right.setOnClickListener(this);
		enter.setOnClickListener(this);
	}

	@Override
	protected void initView() {

		power = findViewById(R.id.power);
		lock = findViewById(R.id.lock);
		stop = findViewById(R.id.stop);
		play_pause = findViewById(R.id.play_pause);
		rear = findViewById(R.id.rear);
		eq = findViewById(R.id.eq);
		fastBack = findViewById(R.id.fast_back);
		fastForward = findViewById(R.id.fast_forward);
		menu = findViewById(R.id.menu);
		up = findViewById(R.id.up);
		down = findViewById(R.id.down);
		left = findViewById(R.id.left);
		right = findViewById(R.id.right);
		enter = findViewById(R.id.enter);

		screen_status = findViewById(R.id.screen_status);
		screen_media_status = findViewById(R.id.screen_media_status);

	}

	@Override
	protected void initData(Bundle arguments) {

		if (mActivity.getCanService() != null) {
			mDataCrown = (CanbusData_Raise_Toyota) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}

	}

	@Override
	public void Refresh(int type, int canID) {

		mDataCrown = (CanbusData_Raise_Toyota) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();

		if (mDataCrown.screen_power == 0) {
			power.setBackground(getResources().getDrawable(
					R.drawable.air_btn_bg));
		} else {
			power.setBackground(getResources().getDrawable(
					R.drawable.air_btn_bg_1));
		}
		if (mDataCrown.screen_lock == 0) {
			lock.setBackground(getResources()
					.getDrawable(R.drawable.air_btn_bg));
		} else {
			lock.setBackground(getResources().getDrawable(
					R.drawable.air_btn_bg_1));
		}

		switch (mDataCrown.screen_status) {
		case 0x00:
			screen_status.setText("OFF");
			break;
		case 0x01:
			screen_status.setText("DISC");
			break;
		case 0x02:
			screen_status.setText("DISC CD");
			break;
		case 0x03:
			screen_status.setText("DISC DVD");
			break;
		case 0x04:
			screen_status.setText("SD");
			break;
		case 0x05:
			screen_status.setText("USB");
			break;
		case 0x06:
			screen_status.setText("A/V");
			break;
		case 0xFF:
			screen_status.setText("UNKNOWN");
			break;
		default:
			break;
		}
		switch (mDataCrown.screen_media_status) {
		case 0x00:
			screen_media_status.setText("Free");
			break;
		case 0x01:
			screen_media_status.setText("Load");
			break;
		case 0x02:
			screen_media_status.setText("Wait");
			break;
		case 0x03:
			screen_media_status.setText("Disc Reading");
			break;
		case 0x04:
			screen_media_status.setText("Play");
			break;
		case 0x06:
			screen_media_status.setText("Eject");
			break;
		case 0x07:
			screen_media_status.setText("Error : " + mDataCrown.screen_errStatus);
			break;
		default:
			break;
		}
	}

	@Override
	public void onClick(View v) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x84;
		data[1] = (byte) 0x02;
		switch (v.getId()) {
		case R.id.power:
			if(mDataCrown.screen_power==1){
				data[2]=0x60;
				data[3]=0x00;
			}else{
				data[2]=0x60;
				data[3]=0x01;
			}
			break;
		case R.id.lock:
			if(mDataCrown.screen_lock==1){
				data[2]=0x61;
				data[3]=0x00;
			}else{
				data[2]=0x61;
				data[3]=0x01;
			}
			break;
		case R.id.stop:
			data[2] = 0x63;
			data[3] = 0x01;
			break;
		case R.id.play_pause:
			data[2] = 0x64;
			data[3] = 0x01;
			break;
		case R.id.rear:
			data[2] = 0x62;
			data[3] = 0x01;
			break;
		case R.id.eq:
			((CanActivity) mActivity).switchFragment(Raise_ToyotaEQFragment.class
					.getName());
			break;
		case R.id.fast_forward:
			data[2] = 0x65;
			data[3] = 0x01;
			mActivity.getCanService().getBaseDecorder()
					.sendCmdToCan(data, data.length);
			data[3] = 0x00;
			break;
			case R.id.fast_back:
				data[2] = 0x66;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.menu:
				data[2] = 0x67;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.up:
				data[2] = 0x68;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.down:
				data[2] = 0x69;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.left:
				data[2] = 0x6A;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.right:
				data[2] = 0x6B;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
			case R.id.enter:
				data[2] = 0x6C;
				data[3] = 0x01;
				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
				data[3] = 0x00;
				break;
		default:
			break;
		}
		if(v.getId() != R.id.eq){
			mActivity.getCanService().getBaseDecorder()
			.sendCmdToCan(data, data.length);
		}
	}


}
