package com.hcn.autocan.raise.Toyota;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class Raise_ToyotaCDFragment extends BaseFragment implements OnClickListener, OnLongClickListener{
	
	private Button repeat,random;
	private Button play,list,pre,next,diskPre,diskNext;

	private TextView currTime,currDisk,singleState,cdTitle,cdArist,
					 diskState1,diskState2,diskState3,diskState4,diskState5,diskState6,diskPlayState;
	
	private CanbusData_Raise_Toyota mDataCrown = null;
	
	Drawable tmpOnDrawable = null;
	Drawable tmpOffDrawable = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.raise_crown_cd_layout;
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

		mDataCrown = (CanbusData_Raise_Toyota) CanApp.GetInstance().getCanService()
				.getBaseDecorder().getCanbusData();
	}
	
	@Override
	protected void setListener() {
		super.setListener();
		
		repeat.setOnClickListener(this);
		random.setOnClickListener(this);
		play.setOnClickListener(this);
		list.setOnClickListener(this);
		pre.setOnClickListener(this);
		next.setOnClickListener(this);
		diskPre.setOnClickListener(this);
		diskNext.setOnClickListener(this);
		
		pre.setOnLongClickListener(this);
		next.setOnLongClickListener(this);

	}

	@Override
	protected void initView() {
		
		repeat=findViewById(R.id.repeat);
		random=findViewById(R.id.random);
		play=findViewById(R.id.UsbPlayBtn);
		list=findViewById(R.id.UsbList);
		pre=findViewById(R.id.UsbFRBtn);
		next=findViewById(R.id.UsbFFBtn);
		diskPre=findViewById(R.id.UsbFileUpBtn);
		diskNext=findViewById(R.id.UsbFileDownBtn);
		currTime=findViewById(R.id.UsbCurrentTime);
		currDisk=findViewById(R.id.UsbCurrentDisk);
		
		diskPlayState=findViewById(R.id.change_status);
		singleState=findViewById(R.id.singlestate);
		cdTitle=findViewById(R.id.cdTitle);
		cdArist=findViewById(R.id.cdArist);
		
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

		mDataCrown = (CanbusData_Raise_Toyota) CanApp.GetInstance().getCanService()
				.getBaseDecorder().getCanbusData();
	}

	@Override
	public void Refresh(int type, int canID) {
		if(mDataCrown == null) {
			mDataCrown = (CanbusData_Raise_Toyota) CanApp.GetInstance().getCanService()
					.getBaseDecorder().getCanbusData();
		}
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
		cdTitle.setText(mDataCrown.cdTitle+ "");
		cdArist.setText(mDataCrown.cdArtist+"");
		currDisk.setText(String.valueOf(mDataCrown.currentDisk));
		currTime.setText(String.valueOf(mDataCrown.currentTimeH)+ ":"+ String.valueOf(mDataCrown.currentTimeM) + ":"+String.valueOf(mDataCrown.currentTimeS));
		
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
		
		if(mDataCrown.repeatState==0){
			repeat.setText(getResources().getString(R.string.repeat_1));
		} else if(mDataCrown.repeatState==1){
			repeat.setText(getResources().getString(R.string.repeat_2));
		} else if (mDataCrown.repeatState==2){
			repeat.setText(getResources().getString(R.string.repeat_3));
		} else if (mDataCrown.repeatState==3){
			repeat.setText("SCAN ON");
		}
		
		
		if(mDataCrown.randomState==0){
			random.setText(getResources().getString(R.string.random_1));
		} else {
			random.setText(getResources().getString(R.string.random_2));
		}
		
		
		switch (mDataCrown.changeStatus) {
			case 0x00:
				diskPlayState.setText("Free");
				break;
			case 0x01:
				diskPlayState.setText("Load");
				//mICBMManager.release(AppMode.AUX);//LBW
				break;
			case 0x02:
				diskPlayState.setText("Wait");
				break;
			case 0x03:
				diskPlayState.setText("Disc Reading");
				break;
			case 0x04:
				diskPlayState.setText("Play");
				//mICBMManager.request(AppMode.AUX);//LBW
				break;
			case 0x06:
				diskPlayState.setText("Eject");
				break;
			case 0x07:
				diskPlayState.setText("Error : " + mDataCrown.errStatus);
				break;
			default:
				break;
			}
	}

	@Override
	public void onClick(View v) {
		byte [] data= new byte[4];
		data[0]=(byte) 0x85;
		data[1]=(byte) 0x02;
		switch (v.getId()) {
		case R.id.repeat:
			data[2]=0x02;
			break;
		case R.id.random:
			data[2]=0x01;
			break;
		case R.id.UsbPlayBtn:
			data[2]=0x03;
			break;
		case R.id.UsbFRBtn:
			data[2]=0x04;
			break;
		case R.id.UsbFFBtn:
			data[2]=0x05;
			break;
		case R.id.UsbFileUpBtn:
			data[2]=0x06;
			break;
		case R.id.UsbFileDownBtn:
			data[2]=0x07;
			break;
		case R.id.UsbList:
			popSelectCdDialog();
			return;
		default:
			break;
		}
		
		CanApp.GetInstance().getCanService().getBaseDecorder()
		.sendCmdToCan(data, data.length);
	}

	@Override
	public boolean onLongClick(View arg0) {
		byte [] data= new byte[4];
		data[0]=(byte) 0x85;
		data[1]=(byte) 0x02;
		switch (arg0.getId()) {
		case R.id.UsbFRBtn:
			//data[2]=0x0A;
			break;
		case R.id.UsbFFBtn:
			//data[2]=0x09;
			break;
		default:
			break;
		}
		CanApp.GetInstance().getCanService().getBaseDecorder()
		.sendCmdToCan(data, data.length);
		return true;
		
	}

		private void popSelectCdDialog(){
		final String[] cdList = new String[]{
				getString(R.string.disc1), getString(R.string.disc2),
				getString(R.string.disc3),getString(R.string.disc4),
				getString(R.string.disc5),getString(R.string.disc6),};
		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
		builder.setTitle(getString(R.string.select_disk_to_load));
		builder.setItems(cdList, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialogInterface, int index) {
				byte [] data= new byte[4];
				data[0]= (byte) 0x85;
				data[1]= 0x02;
				data[2]= 0x08;
				data[3]= (byte) (index+1);
				CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
		});
		builder.show();
	}

}
