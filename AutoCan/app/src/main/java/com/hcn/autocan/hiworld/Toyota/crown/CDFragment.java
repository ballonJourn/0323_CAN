package com.hcn.autocan.hiworld.Toyota.crown;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.widget.Button;
import android.widget.TextView;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class CDFragment extends BaseFragment implements OnClickListener, OnLongClickListener{
	
	private Button scan,diskScan,repeat,diskRepeat,random,diskRandom;
	private Button play,pause,pre,next,diskPre,diskNext;

	private TextView disk1Info,disk2Info,disk3Info,disk4Info,disk5Info,disk6Info,currTime,currDisk,singleState,
					 diskState1,diskState2,diskState3,diskState4,diskState5,diskState6,diskPlayState;
	
	private Canbus_Crown mDataCrown = null;
	
	Drawable tmpOnDrawable = null;
	Drawable tmpOffDrawable = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.hiword_crown_cd_layout;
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
			mDataCrown = (Canbus_Crown) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
	}
	
	@Override
	protected void setListener() {
		super.setListener();
		
		scan.setOnClickListener(this);
		diskScan.setOnClickListener(this);
		repeat.setOnClickListener(this);
		diskRepeat.setOnClickListener(this);
		random.setOnClickListener(this);
		diskRandom.setOnClickListener(this);
		play.setOnClickListener(this);
		pause.setOnClickListener(this);
		pre.setOnClickListener(this);
		next.setOnClickListener(this);
		diskPre.setOnClickListener(this);
		diskNext.setOnClickListener(this);
		
		pre.setOnLongClickListener(this);
		next.setOnLongClickListener(this);

	}

	@Override
	protected void initView() {
		
		scan=findViewById(R.id.scan);
		diskScan=findViewById(R.id.disk_scan);
		repeat=findViewById(R.id.repeat);
		diskRepeat=findViewById(R.id.disk_repeat);
		random=findViewById(R.id.random);
		diskRandom=findViewById(R.id.disk_random);
		play=findViewById(R.id.UsbPlayBtn);
		pause=findViewById(R.id.UsbPauseBtn);
		pre=findViewById(R.id.UsbFRBtn);
		next=findViewById(R.id.UsbFFBtn);
		diskPre=findViewById(R.id.UsbFileUpBtn);
		diskNext=findViewById(R.id.UsbFileDownBtn);
		currTime=findViewById(R.id.UsbCurrentTime);
		currDisk=findViewById(R.id.UsbCurrentDisk);
		
		diskPlayState=findViewById(R.id.change_status);
		singleState=findViewById(R.id.singlestate);
		
		disk1Info=findViewById(R.id.disk1type);
		disk2Info=findViewById(R.id.disk2type);
		disk3Info=findViewById(R.id.disk3type);
		disk4Info=findViewById(R.id.disk4type);
		disk5Info=findViewById(R.id.disk5type);
		disk6Info=findViewById(R.id.disk6type);
		
		diskState1=findViewById(R.id.disk1state);
		diskState2=findViewById(R.id.disk2state);
		diskState3=findViewById(R.id.disk3state);
		diskState4=findViewById(R.id.disk4state);
		diskState5=findViewById(R.id.disk5state);
		diskState6=findViewById(R.id.disk6state);
		
	    tmpOnDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
	    tmpOffDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		
	}

	@Override
	protected void initData(Bundle arguments) {
		
		if (mActivity.getCanService() != null) {
			mDataCrown = (Canbus_Crown) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		
		byte[] pData = new byte[4];
		pData[0]=0x02;
		pData[1]=(byte) 0xf3;
		pData[2]=(byte) 0x01;
		pData[3]=(byte) 0x04;
	}

	@Override
	public void Refresh(int type, int canID) {
		
		mDataCrown = (Canbus_Crown) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		  
		switch (mDataCrown.diskNo) {
		case 1:
			singleState.setText("Disk 1");
			break;
		case 2:
			singleState.setText("Disk 2");
			break;
		case 3:
			singleState.setText("Disk 3");
			break;
		case 4:
			singleState.setText("Disk 4");
			break;
		case 5:
			singleState.setText("Disk 5");
			break;
		case 6:
			singleState.setText("Disk 6");
			break;
		case 0xf:
			singleState.setText("Single CD");
			break;

		default:
			break;
		}
		
		currDisk.setText(String.valueOf(mDataCrown.currentDisk));
		currTime.setText(String.valueOf(mDataCrown.currentTimeM) + ":"+String.valueOf(mDataCrown.currentTimeS));
		
		if(mDataCrown.disk1Status==1){
			 diskState1.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState1.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}
		if(mDataCrown.disk2Status==1){
			 diskState2.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState2.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}

		if(mDataCrown.disk3Status==1){
			 diskState3.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState3.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}

		if(mDataCrown.disk4Status==1){
			 diskState4.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState4.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}

		
		if(mDataCrown.disk5Status==1){
			 diskState5.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState5.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}
		
		if(mDataCrown.disk6Status==1){
			 diskState6.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOnDrawable, null);
		}else{
			 diskState6.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpOffDrawable, null);
		}

		
		if(mDataCrown.disk1Info==1){ 
			disk1Info.setText(getString(R.string.rom_disk));
		}else{
			disk1Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.disk2Info==1){
			disk2Info.setText(getString(R.string.rom_disk));
		}else{
			disk2Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.disk3Info==1){
			disk3Info.setText(getString(R.string.rom_disk));
		}else{
			disk3Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.disk4Info==1){
			disk4Info.setText(getString(R.string.rom_disk));
		}else{
			disk4Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.disk5Info==1){
			disk5Info.setText(getString(R.string.rom_disk));
		}else{
			disk5Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.disk6Info==1){
			disk6Info.setText(getString(R.string.rom_disk));
		}else{
			disk6Info.setText(getString(R.string.cd_disk));
		}
		
		if(mDataCrown.scanState==0){
			scan.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			scan.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		if(mDataCrown.diskScanState==0){
			diskScan.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			diskScan.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		
		if(mDataCrown.repeatState==0){
			repeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			repeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		if(mDataCrown.diskRepeatState==0){
			diskRepeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			diskRepeat.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		if(mDataCrown.randomState==0){
			random.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			random.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		if(mDataCrown.diskRandomState==0){
			diskRandom.setBackground(getResources().getDrawable(R.drawable.air_btn_bg));
		} else {
			diskRandom.setBackground(getResources().getDrawable(R.drawable.air_btn_bg_1));
		}
		
		switch (mDataCrown.changeStatus) {
			case 0x00:
				diskPlayState.setText("Reading TOC");
				break;
			case 0x01:
				diskPlayState.setText("Pause");
				//mICBMManager.release(AppMode.AUX);//LBW
				break;
			case 0x02:
				//mICBMManager.request(AppMode.AUX);//LBW
				diskPlayState.setText("Play");
				break;
			case 0x03:
				diskPlayState.setText("Fast");
				break;
			case 0x04:
				diskPlayState.setText("User Search");
				break;
			case 0x05:
				diskPlayState.setText("Internal Search");
				break;
			case 0x06:
				diskPlayState.setText("Stop");
				//mICBMManager.release(AppMode.AUX);//LBW
				break;
			case 0x07:
				diskPlayState.setText("Rom read");
				break;
			case 0x08:
				diskPlayState.setText("Rom Search");	
				break;
			case 0x09:
				diskPlayState.setText("Retrieving");
				break;
			case 0x0A:
				diskPlayState.setText("Disk changing(User)");
				break;
			case 0x0B:
				diskPlayState.setText("Disk changing(Internal)");		
				break;
			case 0x0C:
				diskPlayState.setText("Eject");
				break;
			case 0xFF:
				diskPlayState.setText("Invalid");
				break;
			default:
				break;
			}
	}

	@Override
	public void onClick(View v) {
		byte [] data= new byte[4];
		data[0]=(byte) 0x02;
		data[1]=(byte) 0xf2;
		switch (v.getId()) {
		case R.id.scan:
			if(mDataCrown.scanState==1){
				data[2]=0x04;
				data[3]=0x00;
			}else{
				data[2]=0x04;
				data[3]=0x01;
			}
			
			break;
		case R.id.disk_scan:
			if(mDataCrown.diskScanState==1){
				data[2]=0x04;
				data[3]=0x00;
			}else{
				data[2]=0x04;
				data[3]=0x02;
			}
			break;
		case R.id.repeat:
			if(mDataCrown.repeatState==1){
				data[2]=0x03;
				data[3]=0x00;
			}else{
				data[2]=0x03;
				data[3]=0x01;
			}
			
			break;
		case R.id.disk_repeat:
			if(mDataCrown.diskRepeatState==1){
				data[2]=0x03;
				data[3]=0x00;
			}else{
				data[2]=0x03;
				data[3]=0x02;
			}
			
			break;
		case R.id.random:
			if(mDataCrown.randomState==1){
				data[2]=0x05;
				data[3]=0x00;
			}else{
				data[2]=0x05;
				data[3]=0x01;
			}
			
			break;
		case R.id.disk_random:
			if(mDataCrown.diskRandomState==1){
				data[2]=0x05;
				data[3]=0x00;
			}else{
				data[2]=0x05;
				data[3]=0x02;
			}
			break;
		case R.id.UsbPlayBtn:
			data[2]=0x01;
			data[3]=0x00;
			break;
		case R.id.UsbPauseBtn:
			data[2]=0x02;
			data[3]=0x00;
			break;
		case R.id.UsbFRBtn:
			data[2]=0x06;
			data[3]=0x01;
			break;
		case R.id.UsbFFBtn:
			data[2]=0x06;
			data[3]=0x00;
			break;
		case R.id.UsbFileUpBtn:
			data[2]=0x07;
			data[3]=0x01;
			break;
		case R.id.UsbFileDownBtn:
			data[2]=0x07;
			data[3]=0x00;
			break;

		default:
			break;
		}
		
		mActivity.getCanService().getBaseDecorder()
		.sendCmdToCan(data, data.length);
	}

	@Override
	public boolean onLongClick(View arg0) {
		byte [] data= new byte[4];
		data[0]=(byte) 0x02;
		data[1]=(byte) 0xf2;
		switch (arg0.getId()) {
		case R.id.UsbFRBtn:
			data[2]=0x08;
			data[3]=0x01;
			break;
		case R.id.UsbFFBtn:
			data[2]=0x08;
			data[3]=0x00;
			break;
		default:
			break;
		}
		mActivity.getCanService().getBaseDecorder()
		.sendCmdToCan(data, data.length);
		return true;
		
	}	

}
