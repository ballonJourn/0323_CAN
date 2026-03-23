package com.hcn.autocan.hiworld.Nissan.Teana;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_CanData;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class CDInfoFragment extends BaseFragment {
	
	private TextView currentCd, currentNum;
	private TextView Cd1Status, Cd2Status, Cd3Status, Cd4Status, Cd5Status, Cd6Status;
	private TextView Cd1Info, Cd2Info, Cd3Info, Cd4Info, Cd5Info, Cd6Info;
	private TextView Minute, Second;
	private TextView ScanStatus, RepeatStatus, FloderPlayStatus, RandomStatus, CDCStatus, CDCTextDispStatus, CDCText;
	Nissan_HW_CanData canbusData = null;
	
	private int[] haveCds = {R.string.no_disc, R.string.have_disc};
	private int[] cdInfo = {R.string.cd_disc, R.string.rom_disc};
	private int[] scanStauses = {R.string.OFF, R.string.scan, R.string.disk_scan};
	private int[] repeatStatuses = {R.string.OFF, R.string.track_repeat, R.string.disk_repeat, R.string.all_disk_repeat};
	private int[] radomStatuses = {R.string.OFF, R.string.random, R.string.disk_random, R.string.all_disk_random};
	private int[] floderStatuses = {R.string.OFF, R.string.rpt_floder, R.string.rdm_floder};
	private int[] displayStatuses = {R.string.no_display, R.string.display};

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.nissan_teana_cd;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		currentCd = findViewById(R.id.currentCd);
		currentNum = findViewById(R.id.currentNum);
		Cd1Status = findViewById(R.id.Cd1Status);
		Cd2Status = findViewById(R.id.Cd2Status);
		Cd3Status = findViewById(R.id.Cd3Status);
		Cd4Status = findViewById(R.id.Cd4Status);
		Cd5Status = findViewById(R.id.Cd5Status);
		Cd6Status = findViewById(R.id.Cd6Status);
		
		Cd1Info = findViewById(R.id.Cd1Info);
		Cd2Info = findViewById(R.id.Cd2Info);
		Cd3Info = findViewById(R.id.Cd3Info);
		Cd4Info = findViewById(R.id.Cd4Info);
		Cd5Info = findViewById(R.id.Cd5Info);
		Cd6Info = findViewById(R.id.Cd6Info);
		
		Minute = findViewById(R.id.Minute);
		Second = findViewById(R.id.Second);
		
		ScanStatus = findViewById(R.id.ScanStatus);
		RepeatStatus = findViewById(R.id.RepeatStatus);
		FloderPlayStatus = findViewById(R.id.FloderPlayStatus);
		RandomStatus = findViewById(R.id.RandomStatus);
		CDCStatus = findViewById(R.id.CDCStatus);
		CDCTextDispStatus = findViewById(R.id.CDCTextDispStatus);
		CDCText = findViewById(R.id.CDCText);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if(CanApp.GetInstance().getCanService() != null){
			canbusData = (Nissan_HW_CanData)
					CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		}
		Refresh(CanBaseData.CanCDType, 0);
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type == CanBaseData.CanCDType){
			CDCTextDispStatus.setText(displayStatuses[canbusData.CDCTextDispStatus]);
			currentCd.setText(mActivity.getString(R.string.current_cd) + canbusData.currentCd + "");
			currentNum.setText(mActivity.getString(R.string.current_repertoire)+":"+canbusData.currentNum + "");
			Cd1Status.setText(haveCds[canbusData.cd1Status]);
			Cd2Status.setText(haveCds[canbusData.cd2Status]);
			Cd3Status.setText(haveCds[canbusData.cd3Status]);
			Cd4Status.setText(haveCds[canbusData.cd4Status]);
			Cd5Status.setText(haveCds[canbusData.cd5Status]);
			Cd6Status.setText(haveCds[canbusData.cd6Status]);
			
			Cd1Info.setText(cdInfo[canbusData.cd1Info]);
			Cd2Info.setText(cdInfo[canbusData.cd2Info]);
			Cd3Info.setText(cdInfo[canbusData.cd3Info]);
			Cd4Info.setText(cdInfo[canbusData.cd4Info]);
			Cd5Info.setText(cdInfo[canbusData.cd5Info]);
			Cd6Info.setText(cdInfo[canbusData.cd6Info]);
			
			Minute.setText("   "+canbusData.Minute + ":");
			Second.setText(canbusData.Second + "");
			
			ScanStatus.setText(scanStauses[canbusData.ScanStatus]);
			RepeatStatus.setText(repeatStatuses[canbusData.RepeatStatus]);
			FloderPlayStatus.setText(floderStatuses[canbusData.FloderPlayStatus]);
			RandomStatus.setText(radomStatuses[canbusData.RandomStatus]);
			
			switch (canbusData.CDCStatus) {
			case 0x00:
				CDCStatus.setText(mActivity.getString(R.string.reading_disk)+canbusData.currentCd);
				break;
			case 0x02:
				CDCStatus.setText(R.string.play);
				break;
			case 0x06:
				CDCStatus.setText(R.string.stop);
				break;
			case 0x0C:
				CDCStatus.setText(R.string.eject);
				break;
			case 0x11:
				CDCStatus.setText(mActivity.getString(R.string.loading_disk)+canbusData.currentCd);
				break;
			case 0x12:
				CDCStatus.setText(R.string.insert_disk);
				break;
			case 0x13:
				CDCStatus.setText(R.string.wait);
				break;
			case 0x14:
				CDCStatus.setText(R.string.busy);
				break;
			case 0x15:
				CDCStatus.setText(R.string.select_disk_to_load);
				break;
			case 0x16:
				CDCStatus.setText(R.string.select_disk_to_eject);
				break;
			case 0x17:
				CDCStatus.setText(R.string.disk_error);
				break;
			case 0xFF:
				CDCStatus.setText(R.string.invalid);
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
