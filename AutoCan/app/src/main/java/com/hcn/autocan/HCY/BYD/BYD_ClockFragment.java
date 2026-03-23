package com.hcn.autocan.HCY.BYD;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class BYD_ClockFragment extends BaseFragment implements OnClickListener{

	Button min, hour, clock, rdm, rpt, st, sdcard, disc;
	int d_rdm, d_rpt, d_st, d_sdcard, d_disc = 0;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.byd_clock_frag;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		min = findViewById(R.id.min);
		min.setOnClickListener(this);
		hour = findViewById(R.id.hour);
		hour.setOnClickListener(this);
		clock = findViewById(R.id.clock);
		clock.setOnClickListener(this);
		rdm = findViewById(R.id.rdm);
		rdm.setOnClickListener(this);
		rpt = findViewById(R.id.rpt);
		rpt.setOnClickListener(this);
		st = findViewById(R.id.st);
		st.setOnClickListener(this);
		sdcard = findViewById(R.id.sd);
		sdcard.setOnClickListener(this);
		disc = findViewById(R.id.disc);
		disc.setOnClickListener(this);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		int temp = 0;
		switch(v.getId()){
		case R.id.min:
			temp = 128;
			break;
		case R.id.hour:
			temp = 64;
			break;
		case R.id.clock:
			temp = 32;
			break;
		case R.id.rdm:
			if(rdm.isSelected()){
				rdm.setSelected(false);
				d_rdm = 0;
			}else{
				rdm.setSelected(true);
				d_rdm = 1;
			}
			break;
		case R.id.rpt:
			if(rpt.isSelected()){
				rpt.setSelected(false);
				d_rpt = 0;
			}else{
				rpt.setSelected(true);
				d_rpt = 1;
			}
			break;
		case R.id.st:
			if(st.isSelected()){
				st.setSelected(false);
				d_st = 0;
			}else{
				st.setSelected(true);
				d_st = 1;
			}
			break;
		case R.id.sd:
			if(sdcard.isSelected()){
				sdcard.setSelected(false);
				d_sdcard = 0;
			}else{
				sdcard.setSelected(true);
				d_sdcard = 1;
			}
			break;
		case R.id.disc:
			if(disc.isSelected()){
				disc.setSelected(false);
				d_disc = 0;
			}else{
				disc.setSelected(true);
				d_disc = 1;
			}
			break;
		}
		byte[] data = new byte[5];
		data[0] = (byte) 0xFD;
		data[1] = 0x04;
		data[2] = 0x06;
		data[3] = (byte) (temp + 16*d_rdm + 8*d_rpt + 4*d_st + 2*d_sdcard + d_disc);
		data[4] = (byte)((data[1]+data[2]+data[3])&0xFF);
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		if(temp != 0){
			data[3] = (byte) (16*d_rdm + 8*d_rpt + 4*d_st + 2*d_sdcard + d_disc);
			data[4] = (byte)((data[1]+data[2]+data[3])&0xFF);
			mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		}
		data = null;
	}

}
