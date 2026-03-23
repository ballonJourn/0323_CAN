package com.hcn.autocan.raise.Nissan;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class NissanRaiseCDInfoFragment extends BaseFragment {
	
	private TextView currentCd, currentNum;
	private TextView Cd1Status, Cd2Status, Cd3Status, Cd4Status, Cd5Status, Cd6Status;
	private TextView Minute, Second;
	private TextView ScaneStatus, WMAStatus, MP3Status, FolderStatus, PlayModeStatus, CDWorkModeStatus, CDCTextDispStatus;
	private TextView CDCText;
	CanbusData_Nissan canbusData = null;
	
	private int[] displayStatuses = {R.string.no_display, R.string.display};
	private int[] haveCds = {R.string.no_disc, R.string.have_disc, R.string.importing_and_export_discs};
	private int[] statuses = {R.string.OFF, R.string.ON};
	
	private int[] playModes = {
			R.string.all_disc_rpt, R.string.one_disc_rpt, R.string.one_track_rpt, R.string.one_disc_rdm,
			R.string.all_disc_rdm, R.string.rdm_floder, R.string.rpt_floder,R.string.nomal_play
	};

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.nissan_raise_cd;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		
		canbusData = (CanbusData_Nissan) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		
		currentCd = findViewById(R.id.currentCd);
		currentNum = findViewById(R.id.currentNum);
		Cd1Status = findViewById(R.id.Cd1Status);
		Cd2Status = findViewById(R.id.Cd2Status);
		Cd3Status = findViewById(R.id.Cd3Status);
		Cd4Status = findViewById(R.id.Cd4Status);
		Cd5Status = findViewById(R.id.Cd5Status);
		Cd6Status = findViewById(R.id.Cd6Status);
				
		Minute = findViewById(R.id.Minute);
		Second = findViewById(R.id.Second);
		
		ScaneStatus = findViewById(R.id.ScaneStatus);
		WMAStatus = findViewById(R.id.WMAStatus);
		MP3Status = findViewById(R.id.MP3Status);
		FolderStatus = findViewById(R.id.FolderStatus);
		PlayModeStatus = findViewById(R.id.PlayModeStatus);
		CDWorkModeStatus = findViewById(R.id.CDWorkModeStatus);
		CDCTextDispStatus = findViewById(R.id.CDCTextDispStatus);
		CDCText = findViewById(R.id.CDCText);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		Refresh(CanBaseData.CanCDType, 0);
	}

	int colorSelected = Color.parseColor("#ff0000");
	int colorUnselect = Color.parseColor("#000000");
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type == CanBaseData.CanCDType){
			CDCTextDispStatus.setText(displayStatuses[canbusData.CDCTextDispStatus]);
			currentCd.setText(mActivity.getString(R.string.current_cd)+":"+ canbusData.currentCd + "");
			currentNum.setText(mActivity.getString(R.string.current_repertoire)+":"+canbusData.currentNum + "");
			Cd1Status.setText(haveCds[canbusData.cd1Status]);
			Cd2Status.setText(haveCds[canbusData.cd2Status]);
			Cd3Status.setText(haveCds[canbusData.cd3Status]);
			Cd4Status.setText(haveCds[canbusData.cd4Status]);
			Cd5Status.setText(haveCds[canbusData.cd5Status]);
			Cd6Status.setText(haveCds[canbusData.cd6Status]);
			
			Minute.setText("   "+canbusData.Minute + ":");
			Second.setText(canbusData.Second + "");
			
			ScaneStatus.setText(statuses[canbusData.CDScaneStatus]);
			WMAStatus.setText(statuses[canbusData.WMAStatus]);
			MP3Status.setText(statuses[canbusData.MP3Status]);
			FolderStatus.setText(statuses[canbusData.FolderStatus]);
			PlayModeStatus.setText(playModes[canbusData.CdPlayMode]);
			
			switch (canbusData.CDCStatus) {
			case 0x00:
				CDWorkModeStatus.setText(R.string.play);
				break;
			case 0x01:
				CDWorkModeStatus.setText(mActivity.getString(R.string.reading_disk)+canbusData.currentCd);
				break;
			case 0x02:
				CDWorkModeStatus.setText(mActivity.getString(R.string.loading_disk)+canbusData.currentCd);
				break;
			case 0x03:
				CDWorkModeStatus.setText(R.string.insert_disk);
				break;
			case 0x04:
				CDWorkModeStatus.setText(R.string.busy);
				break;
			case 0x05:
				CDWorkModeStatus.setText(mActivity.getString(R.string.eject)+canbusData.currentCd);
				break;
			case 0x06:
				CDWorkModeStatus.setText(R.string.select_disk_to_load);
				break;
			case 0x07:
				CDWorkModeStatus.setText(R.string.select_disk_to_eject);
				break;
			case 0x08:
				CDWorkModeStatus.setText(R.string.disk_error);
				break;
			}
			
			if(canbusData.CDCTextDispStatus == 0){
				CDCText.setVisibility(View.GONE);
			}else{
				CDCText.setVisibility(View.VISIBLE);
			}
			
			if(null != canbusData.CDCText){
				CDCText.setText(canbusData.CDCText);
			}
			
		}
	}
		
}
