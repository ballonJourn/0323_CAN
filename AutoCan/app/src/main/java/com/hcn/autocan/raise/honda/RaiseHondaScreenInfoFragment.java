package com.hcn.autocan.raise.honda;

import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.Util;

/**
 * Created by xieyuguang
 * Date: 2020/9/28
 * Description:
 * 车型：本田09-14奥德赛,八代雅阁，13款歌诗图
 * 协议：睿志诚_本田凌派&杰德&歌诗图_串口通讯协议V1.30.000
 * 功能：用于显示原车的菜单项信息、原车音量，原车时间、声道信息、原车媒体源
 */
public class RaiseHondaScreenInfoFragment extends BaseFragment {

	private  CanData_Raise_Honda mCanbusData;

	private TextView title,line1,line2,line3,time,volume,soundChannel,mediaSource,mediaOther;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.raise_honda_screen_info;
	}

	@Override
	protected void initView() {
		title = findViewById(R.id.title);
		line1 = findViewById(R.id.line1);
		line2 = findViewById(R.id.line2);
		line3 = findViewById(R.id.line3);
		time = findViewById(R.id.time);
		volume = findViewById(R.id.car_volume);
		soundChannel = findViewById(R.id.sound_channel);
		mediaSource = findViewById(R.id.media_source);
		mediaOther = findViewById(R.id.media_other);
	}

	@Override
	protected void initData(Bundle arguments) {
		mCanbusData = (CanData_Raise_Honda) CanApp.GetInstance().getCanService()
				.getBaseDecorder().getCanbusData();
	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanSetUIType2){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null || getActivity() == null || title == null){
			return;
		}
		//时间与菜单
		title.setText(mCanbusData.strTitle);
		line1.setText(mCanbusData.strMenuLine1);
		if(mCanbusData.attrLine1 == 1){
			line1.setTextColor(getResources().getColor(R.color.red));
		}else{
			line1.setTextColor(getResources().getColor(R.color.white));
		}
		line2.setText(mCanbusData.strMenuLine2);
		if(mCanbusData.attrLine2 == 1){
			line2.setTextColor(getResources().getColor(R.color.red));
		}else{
			line2.setTextColor(getResources().getColor(R.color.white));
		}
		line3.setText(mCanbusData.strMenuLine3);
		if(mCanbusData.attrLine3 == 1){
			line3.setTextColor(getResources().getColor(R.color.red));
		}else{
			line3.setTextColor(getResources().getColor(R.color.white));
		}
		time.setText(mCanbusData.carTime);
		//原车音量
		if(mCanbusData.carVolume == 0){
			volume.setText(getString(R.string.bnr_hd_valume) + ": " + getString(R.string.no_display));
		}else {
			volume.setText(getString(R.string.bnr_hd_valume) + ": " + mCanbusData.carVolume);
		}
		//声道
		if(mCanbusData.carSoundChannel == 0){
			soundChannel.setText(getString(R.string.voice_channel_set) + ": " + getString(R.string.od_car_DVD));
		}else {
			soundChannel.setText(getString(R.string.voice_channel_set) + ": " + getString(R.string.od_car_AUX));
		}
		//媒体源及其扩展
		String type = getString(R.string.car_current_media_source)+": ";
		switch(mCanbusData.carSource){
			case 0x01:
				type += "FM1";
				break;
			case 0x02:
				type += "FM2";
				break;
			case 0x03:
				type += "AM";
				break;
			case 0x04:
				type += "CD";
				break;
			case 0x05:
				type += "AUX";
				break;
			case 0x06:
				type += getString(R.string.main_usb);
				break;
			default:
				type += getString(R.string.no_media_source);
				break;
		}
		mediaSource.setText(type);
		if(mCanbusData.carSource == 0x04){
			String msg = getString(R.string.oudi_disk)+":";
			if(mCanbusData.cdSourceDiskNum == 0) {
				msg += "--     ";
			}else{
				msg += (mCanbusData.cdSourceDiskNum+"    ");
			}
			msg += (getString(R.string.mazda_qumu)+mCanbusData.cdSourceTrackNum+"   ");
			switch(mCanbusData.cdSourceState){
				case 1:
					msg += (getString(R.string.bnr_hd_cd_sigal)+"   ");
					break;
				case 2:
					msg += (getString(R.string.bnr_hd_cd_random)+"   ");
					break;
				case 3:
					msg += (getString(R.string.bnr_hd_scan)+"-"
							+getString(R.string.mazda_qumu)+"   ");
					break;
				case 4:
					msg += (getString(R.string.bnr_hd_scan)+"-"
							+getString(R.string.odyssey_8)+"   ");
					break;
				default:
					msg += "Normal    ";
					break;
			}
			String haveDiscIndex = "";
			if (Util.getData(mCanbusData.cdSourceDiskState, 0) == 1) {
				haveDiscIndex += haveDiscIndex + "1";
			}
			if (Util.getData(mCanbusData.cdSourceDiskState, 1) == 1) {
				haveDiscIndex += "2";
			}
			if (Util.getData(mCanbusData.cdSourceDiskState, 2) == 1) {
				haveDiscIndex += "3";
			}
			if (Util.getData(mCanbusData.cdSourceDiskState, 3) == 1) {
				haveDiscIndex += "4";
			}
			if (Util.getData(mCanbusData.cdSourceDiskState, 4) == 1) {
				haveDiscIndex += "5";
			}
			if (Util.getData(mCanbusData.cdSourceDiskState, 5) == 1) {
				haveDiscIndex += "6";
			}
			if(haveDiscIndex.equals("")) {
				msg += (getString(R.string.six_disc_status) + ":"
						+ (getString(R.string.have_no_discs)) + "   ");
			} else if (haveDiscIndex.equals("123456")) {
				msg += (getString(R.string.six_disc_status) + ":" + (getString(
						R.string.have_discs)) + "   ");
			}else {
				msg += (getString(R.string.six_disc_status) + ":"
						+ haveDiscIndex + getString(R.string.have_disc)
						+ "," + getString(R.string.other_no_disc) + "   ");
			}
			msg += (mCanbusData.cdSourceMinute + ":" + mCanbusData.cdSourceSecond + "   ");
			switch (mCanbusData.cdDiskState) {
				case 1:
					msg += (getString(R.string.rom_read) + "   ");
					break;
				case 2:
					msg += (getString(R.string.change_disc) + "   ");
					break;
				case 3:
					msg += (getString(R.string.media_mdi_eject) + "   ");
					break;
				default:
					msg += (getString(R.string.bnr_jp_play) + "   ");
					break;
			}
			mediaOther.setText(msg);
		}else if(mCanbusData.carSource == 0x06) {
			String msg = getString(R.string.folder_num) + ":";
			if (mCanbusData.usbSourceFolderNum == 0) {
				msg += "--     ";
			} else {
				msg += (mCanbusData.usbSourceFolderNum + "    ");
			}
			msg += (getString(R.string.mazda_qumu) + mCanbusData.usbSourceTrackNum + "   ");
			switch (mCanbusData.usbSourceState) {
				case 1:
					msg += (getString(R.string.bnr_hd_cd_sigal) + "   ");
					break;
				case 2:
					msg += (getString(R.string.bnr_hd_cd_random) + "   ");
					break;
				case 3:
					msg += (getString(R.string.bnr_hd_scan)+"-"
							+getString(R.string.mazda_qumu)+"   ");
					break;
				case 4:
					msg += (getString(R.string.bnr_hd_scan)+"-"
							+getString(R.string.folder)+"   ");
					break;
				default:
					msg += "Normal    ";
					break;
			}
			msg += (mCanbusData.usbSourceMinute + ":" + mCanbusData.usbSourceSecond + "   ");
			switch (mCanbusData.usbDiskState) {
				case 1:
					msg += (getString(R.string.connected_device) + "   ");
					break;
				case 2:
					msg += (getString(R.string.no_device_connected) + "   ");
					break;
				case 3:
					msg += (getString(R.string.reading_device) + "   ");
					break;
				default:
					msg += (getString(R.string.bnr_jp_play) + "   ");
					break;
			}
			mediaOther.setText(msg);
		}else{
			mediaOther.setText("");
		}
	}

}
