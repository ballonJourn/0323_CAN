package com.hcn.autocan.hiworld.Toyota.crown;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class RadioFragment extends BaseFragment implements OnClickListener, OnLongClickListener{
	
	private TextView freq,freqBrand,st,state,amst;
	private Button seekUp,seekDown,preset1,preset2,preser3,preset4,preset5,preset6,
				   brand,presetScan,scan,autoStore;
	
	private Canbus_Crown mDataCrown = null;
	@Override
	protected int setLayoutResouceId() {
		return R.layout.hiword_crown_radio;
	}

	@Override
	protected void initView() {
		amst=findViewById(R.id.am_st);
		st=findViewById(R.id.st);
		state=findViewById(R.id.turn_state);
		freq=findViewById(R.id.current_radio);
		freqBrand=findViewById(R.id.frep_brand);
		seekUp=findViewById(R.id.seek_up);
		seekDown=findViewById(R.id.seek_down);
		preset1=findViewById(R.id.preset1);
		preset2=findViewById(R.id.preset2);
		preser3=findViewById(R.id.preset3);
		preset4=findViewById(R.id.preset4);
		preset5=findViewById(R.id.preset5);
		preset6=findViewById(R.id.preset6);
		brand=findViewById(R.id.brand_btn);
		presetScan=findViewById(R.id.preset_scan);
		scan=findViewById(R.id.scan);
		autoStore=findViewById(R.id.auto_store);
		
	}
	
	@Override
	protected void setListener() {
		super.setListener();
		
		 seekUp.setOnClickListener(this);
		 seekDown.setOnClickListener(this);
		 preset1.setOnClickListener(this);
		 preset2.setOnClickListener(this);
		 preser3.setOnClickListener(this);
		 preset4.setOnClickListener(this);
		 preset5.setOnClickListener(this);
		 preset6.setOnClickListener(this);
		brand.setOnClickListener(this);
		 

		 presetScan.setOnLongClickListener(this);
		 autoStore.setOnLongClickListener(this);
		 seekUp.setOnLongClickListener(this);
		 seekDown.setOnLongClickListener(this);
			
	}

	@Override
	protected void initData(Bundle arguments) {
		if (mActivity.getCanService() != null) {
			mDataCrown = (Canbus_Crown) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		
			if(mDataCrown.turmAmSt==1){
				amst.setText("AM ST ON");
			}else{
				amst.setText("AM ST OFF");
			}
			
			if(mDataCrown.turnSt==1){
				st.setText("ST ON");
			}else{
				st.setText("ST OFF");
			}
			
			switch (mDataCrown.turnStatus) {
			case 0x01:
				state.setText("SEEK+");
				break;
			case 0x02:
				state.setText("SEEK-");	
				break;
		
			case 0x03:
				state.setText("Auto Seek");	
				break;
		
			case 0x04:
				state.setText("Tune +");	
				break;
		
			case 0x05:
				state.setText("Tune -");	
				break;
		
			case 0x06:
				state.setText("Scan");	
				break;
			case 0xff:
				state.setText("Invalid");	
				break;

			default:
				break;
			}
			
			freq.setText(String.valueOf(mDataCrown.turnFreq/100f));
			if(mDataCrown.turnBrand==0){
				freqBrand.setText(String.valueOf("FM"));
			}else if(mDataCrown.turnBrand==1){
				freqBrand.setText(String.valueOf("AM"));
			}else if(mDataCrown.turnBrand==2){
				freqBrand.setText(String.valueOf("FM1"));
			}else if(mDataCrown.turnBrand==3){
				freqBrand.setText(String.valueOf("FM2"));
			}
			
			preset1.setText(String.valueOf(mDataCrown.preset1/100f));
			preset2.setText(String.valueOf(mDataCrown.preset2/100f));
			preser3.setText(String.valueOf(mDataCrown.preset3/100f));
			preset4.setText(String.valueOf(mDataCrown.preset4/100f));
			preset5.setText(String.valueOf(mDataCrown.preset5/100f));
			preset6.setText(String.valueOf(mDataCrown.preset6/100f));
		
	}

	@Override
	public void onClick(View v) {
		byte [] data= new byte[4];
		data[1]=(byte) 0xf1;
		data[0]=0x02;
		switch (v.getId()) {
		case R.id.seek_up:
			data[2]=0x02;
			data[3]=0x01;
			break;
		case R.id.seek_down:
			data[2]=0x02;
			data[3]=0x00;
			break;
		case R.id.preset1:
			data[2]=0x08;
			data[3]=0x01;
			break;
		case R.id.preset2:
			data[2]=0x08;
			data[3]=0x02;
			break;
		case R.id.preset3:
			data[2]=0x08;
			data[3]=0x03;
			break;
		case R.id.preset4:
			data[2]=0x08;
			data[3]=0x04;
			break;
		case R.id.preset5:
			data[2]=0x08;
			data[3]=0x05;
			break;
		case R.id.preset6:
			data[2]=0x08;
			data[3]=0x06;
			break;
		case R.id.preset_scan:
			data[2]=0x06;
			data[3]=0x01;
			break;
		case R.id.scan:
			data[2]=0x05;
			data[3]=0x01;
			break;
		case R.id.brand_btn:
			if(mDataCrown.turnBrand==1){ //am
				data[2]=0x03;
				data[3]=0x01;
			}else if(mDataCrown.turnBrand==2){//fm1
				data[2]=0x03;
				data[3]=0x02;
			}else{ //fm2
				data[2]=0x03;
				data[3]=0x00;
			}
			break;
		case R.id.auto_store:
			data[2]=0x07;
			data[3]=0x01;
			break;

		default:
			break;
		}
		mActivity.getCanService().getBaseDecorder()
		.sendCmdToCan(data, data.length);
	}

	@Override
	public boolean onLongClick(View v) {
		byte [] data= new byte[4];
		data[0]=0x02;
		data[1]=(byte) 0xf1;
		switch (v.getId()) {
			case R.id.auto_store:
				data[2]=0x07;
				data[3]=0x00;
				break;
			case R.id.preset_scan:
				data[2]=0x06;
				data[3]=0x00;
				break;
			case R.id.scan:
				data[2]=0x05;
				data[3]=0x00;
				break;
			case R.id.seek_up:
				data[2]=0x01;
				data[3]=0x01;
				break;
			case R.id.seek_down:
				data[2]=0x01;
				data[3]=0x00;
				break;
			default:
				break;
		}
		
		mActivity.getCanService().getBaseDecorder()
			.sendCmdToCan(data, data.length);
		return false;
	}

}
