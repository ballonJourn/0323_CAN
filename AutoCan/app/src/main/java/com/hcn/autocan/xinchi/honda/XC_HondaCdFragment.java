package com.hcn.autocan.xinchi.honda;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

/**
 * Created by xieyuguang
 * Date: 2020/6/12
 * Description:
 */
public class XC_HondaCdFragment extends BaseFragment {

	CanData_XC_Honda mCanbusData;

	View lltext, lllist;

	TextView titleCurDiscNum,valueCurDiscNum,titleFolderNum,valueFolderNum,
	titlePlayMode, valuePlayMode, titleWorkState, valueWorkState,titleCurTrackNum,valueCurTrackNum,
	titleCurTime, valueCurTime;
	TextView titleDisc1,titleDisc2,titleDisc3,titleDisc4,titleDisc5,titleDisc6,
			titleList1,titleList2,titleList3,
			titleAlbumName,titleTrackName,titleArtistName,titleFolderName,titleFileName,
			valueDisc1,valueDisc2,valueDisc3,valueDisc4,valueDisc5,valueDisc6,
			valueList1,valueList2,valueList3,
			valueAlbumName,valueTrackName,valueArtistName,valueFolderName,valueFileName;
	@Override
	protected int setLayoutResouceId() {
		return R.layout.layout_cd;
	}

	@Override
	protected void initView() {
		mCanbusData = (CanData_XC_Honda)
				CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		titleCurDiscNum = (TextView) findViewById(R.id.tv_title1);
		titleCurDiscNum.setText(R.string.xbs_cur_disk);
		titleFolderNum = (TextView) findViewById(R.id.tv_title2);
		titleFolderNum.setText(getString(R.string.folder_num)+":");
		titlePlayMode = (TextView) findViewById(R.id.tv_title3);
		titlePlayMode.setText(R.string.xbs_playmode);
		titleWorkState = (TextView) findViewById(R.id.tv_title4);
		titleWorkState.setText(R.string.xbs_workstate);
		titleCurTrackNum = (TextView) findViewById(R.id.tv_title5);
		titleCurTrackNum.setText(R.string.xbs_cur_song);
		titleCurTime = (TextView) findViewById(R.id.tv_title6);
		titleCurTime.setText(R.string.xbs_playtime);
		//
		titleDisc1 = (TextView) findViewById(R.id.disc1);
		titleDisc1.setText("Disc1:");
		titleDisc2 = (TextView) findViewById(R.id.disc2);
		titleDisc2.setText("Disc2:");
		titleDisc3 = (TextView) findViewById(R.id.disc3);
		titleDisc3.setText("Disc3:");
		titleDisc4 = (TextView) findViewById(R.id.disc4);
		titleDisc4.setText("Disc4:");
		titleDisc5 = (TextView) findViewById(R.id.disc5);
		titleDisc5.setText("Disc5:");
		titleDisc6 = (TextView) findViewById(R.id.disc6);
		titleDisc6.setText("Disc6:");
		//
		titleAlbumName = (TextView) findViewById(R.id.text_title1);
		titleAlbumName.setText("ALBUM NAME:");
		titleTrackName = (TextView) findViewById(R.id.text_title2);
		titleTrackName.setText("TRACK NAME:");
		titleArtistName = (TextView) findViewById(R.id.text_title3);
		titleArtistName.setText("ARTIST NAME:");
		titleFolderName = (TextView) findViewById(R.id.text_title4);
		titleFolderName.setText("FOLDER NAME:");
		titleFileName = (TextView) findViewById(R.id.text_title5);
		titleFileName.setText("FILENAME:");
		//
		titleList1 = (TextView) findViewById(R.id.list_title1);
		titleList1.setText("List1:");
		titleList2 = (TextView) findViewById(R.id.list_title2);
		titleList2.setText("List2:");
		titleList3 = (TextView) findViewById(R.id.list_title3);
		titleList3.setText("List3:");
		//
		lltext = findViewById(R.id.ll_text);
		lllist = findViewById(R.id.ll_list);
		//
		valueCurDiscNum = (TextView) findViewById(R.id.tv_value1);
		valueFolderNum = (TextView) findViewById(R.id.tv_value2);
		valuePlayMode = (TextView) findViewById(R.id.tv_value3);
		valueWorkState = (TextView) findViewById(R.id.tv_value4);
		valueCurTrackNum = (TextView) findViewById(R.id.tv_value5);
		valueCurTime = (TextView) findViewById(R.id.tv_value6);
		//
		valueDisc1 = (TextView) findViewById(R.id.disc1_value);
		valueDisc2 = (TextView) findViewById(R.id.disc2_value);
		valueDisc3 = (TextView) findViewById(R.id.disc3_value);
		valueDisc4 = (TextView) findViewById(R.id.disc4_value);
		valueDisc5 = (TextView) findViewById(R.id.disc5_value);
		valueDisc6 = (TextView) findViewById(R.id.disc6_value);
		//
		valueAlbumName = (TextView) findViewById(R.id.text_value1);
		valueTrackName = (TextView) findViewById(R.id.text_value2);
		valueArtistName = (TextView) findViewById(R.id.text_value3);
		valueFolderName = (TextView) findViewById(R.id.text_value4);
		valueFileName = (TextView) findViewById(R.id.text_value5);
		//
		valueList1 = (TextView) findViewById(R.id.list_value1);
		valueList2 = (TextView) findViewById(R.id.list_value2);
		valueList3 = (TextView) findViewById(R.id.list_value3);
		//
		updateUI();

	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanCDType){
			updateUI();
		}
	}

	private void updateUI(){
		if(mCanbusData == null) return;
		/*
		if(mCanbusData.text_list_display == 0){
			lllist.setVisibility(View.GONE);
			lltext.setVisibility(View.GONE);
		}else if(mCanbusData.text_list_display == 1){
			lllist.setVisibility(View.GONE);
			lltext.setVisibility(View.VISIBLE);
		}else if(mCanbusData.text_list_display == 2){
			lllist.setVisibility(View.VISIBLE);
			lltext.setVisibility(View.GONE);
		}
		*/
		if(mCanbusData.currentDiscNum == 0xFF){
			valueCurDiscNum.setText(R.string.xbs_single_cd);
		}else if(mCanbusData.currentDiscNum>=0 && mCanbusData.currentDiscNum <=6){
			valueCurDiscNum.setText(mCanbusData.currentDiscNum+"");
		}
		valueFolderNum.setText(mCanbusData.folderNum+"");
		switch(mCanbusData.playMode){
			case 0:
				valuePlayMode.setText("Normal play");
				break;
			case 1:
				valuePlayMode.setText("Repeat one track");
				break;
			case 2:
				valuePlayMode.setText("Repeat all");
				break;
			case 3:
				valuePlayMode.setText("Radom");
				break;
			case 4:
				valuePlayMode.setText("Scan");
				break;
			case 5:
				valuePlayMode.setText("D-scan");
				break;
			case 6:
				valuePlayMode.setText("Repeat one fld");
				break;
			case 7:
				valuePlayMode.setText("Random in fld");
				break;
			case 8:
				valuePlayMode.setText("Scan fld");
				break;
		}
		switch(mCanbusData.workSate){
			case 0:
				valueWorkState.setText("Playing");
				break;
			case 1:
				valueWorkState.setText("No disc");
				break;
			case 2:
				valueWorkState.setText("Busy");
				break;
			case 3:
				valueWorkState.setText("Load");
				break;
			case 4:
				valueWorkState.setText("Read");
				break;
			case 5:
				valueWorkState.setText("Eject");
				break;
			case 6:
				valueWorkState.setText("Fast forward");
				break;
			case 7:
				valueWorkState.setText("Fast backward");
				break;
			case 8:
				valueWorkState.setText("Disc error");
				break;
			case 9:
				valueWorkState.setText("NO DATA");
				break;
			case 10:
				valueWorkState.setText("NO SONG");
				break;
			case 11:
				valueWorkState.setText("USB LOAD");
				break;
			case 12:
				valueWorkState.setText("UNSUPPORTED");
				break;
		}
		valueCurTrackNum.setText(mCanbusData.currentTrack+"");
		valueCurTime.setText(mCanbusData.currentTimeMinute+":"+mCanbusData.currentTimeSecond);
		//
		valueDisc1.setText(getDiscString(mCanbusData.disc1));
		valueDisc2.setText(getDiscString(mCanbusData.disc2));
		valueDisc3.setText(getDiscString(mCanbusData.disc3));
		valueDisc4.setText(getDiscString(mCanbusData.disc4));
		valueDisc5.setText(getDiscString(mCanbusData.disc5));
		valueDisc6.setText(getDiscString(mCanbusData.disc6));
		//
		valueAlbumName.setText(mCanbusData.albumName);
		valueTrackName.setText(mCanbusData.trackName);
		valueArtistName.setText(mCanbusData.artistName);
		valueFolderName.setText(mCanbusData.folderName);
		valueFileName.setText(mCanbusData.fileNmae);
		//
		valueList1.setText(mCanbusData.cdList1);
		valueList2.setText(mCanbusData.cdList2);
		valueList3.setText(mCanbusData.cdList3);
	}

	private String getDiscString(int data){
//		Log.i("XYG","get disc string "+data);
		switch (data){
			case 0:
				return "No disc";
			case 2:
				return "Disc outside";
			case 3:
				return "Disc inside";
			case 4:
				return "Disc playing";
			case 5:
				return "Disc loading";
			default:
				return "--";
		}
	}
}
