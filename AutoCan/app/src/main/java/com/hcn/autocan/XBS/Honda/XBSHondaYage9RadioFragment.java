package com.hcn.autocan.XBS.Honda;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class XBSHondaYage9RadioFragment extends BaseFragment implements
		OnClickListener {

	XBSHondaYage9CanData mCanbusData = null;

	TextView tvBand, tvFreq, tvPreset, tvST, mStorageUpdate, tvSCANE,
			mPresetTotal, mStorageTotal, mStorageNumber = null;
	GridView mPresetList = null;
	private SimpleAdapter mSimAdapter;
	Button mBandSwich, mChannelNext, mChannelPrev, mSeekPlus, mSeekSub,
			mChannel, mSave, mBtsPlus, mBtsSub, mScan, mStorage, mFresh = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.xbs_yage9_radio;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub

		tvBand = findViewById(R.id.xbs_radio_band);
		tvFreq = findViewById(R.id.xbs_cur_freq);
		tvPreset = findViewById(R.id.xbs_radio_preset);
		tvST = findViewById(R.id.xbs_radio_st);
		tvSCANE = findViewById(R.id.xbs_radio_scane);
		mStorageUpdate = findViewById(R.id.storage_update);
		mPresetTotal = findViewById(R.id.xbs_raido_preset_total);
		mStorageTotal = findViewById(R.id.storage_total);
		mStorageNumber = findViewById(R.id.storage_number);
		mPresetList = (GridView) findViewById(R.id.freq_list);

		mBandSwich = (Button) findViewById(R.id.band_swich);
		mBandSwich.setOnClickListener(this);
		mChannelNext = (Button) findViewById(R.id.channel_next);
		mChannelNext.setOnClickListener(this);
		mChannelPrev = (Button) findViewById(R.id.channel_prev);
		mChannelPrev.setOnClickListener(this);
		mSeekPlus = (Button) findViewById(R.id.seek_plus);
		mSeekPlus.setOnClickListener(this);
		mSeekSub = (Button) findViewById(R.id.seek_sub);
		mSeekSub.setOnClickListener(this);
		mChannel = (Button) findViewById(R.id.channel);
		mChannel.setOnClickListener(this);
		mSave = (Button) findViewById(R.id.radio_save);
		mSave.setOnClickListener(this);
		mBtsPlus = (Button) findViewById(R.id.bts_plus);
		mBtsPlus.setOnClickListener(this);
		mBtsSub = (Button) findViewById(R.id.bts_sub);
		mBtsSub.setOnClickListener(this);
		mScan = (Button) findViewById(R.id.scan);
		mScan.setOnClickListener(this);
		mStorage = (Button) findViewById(R.id.storage);
		mStorage.setOnClickListener(this);
		mFresh = (Button) findViewById(R.id.refresh);
		mFresh.setOnClickListener(this);

		updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			mCanbusData = (XBSHondaYage9CanData) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type == CanBaseData.CanSetUIType1) {
			updateUI();
		}
	}

	private void updateUI() {
		if (mCanbusData == null) {
			if (mActivity.getCanService() != null) {
				mCanbusData = (XBSHondaYage9CanData) mActivity.getCanService()
						.getBaseDecorder().getCanbusData();
			}
			return;
		}
		if (mCanbusData.mBand == 0) {
			tvBand.setText("FM");
			tvFreq.setText(mCanbusData.mCurFreq + "MHz");
		} else if (mCanbusData.mBand == 1) {
			tvBand.setText("AM");
			tvFreq.setText(mCanbusData.mCurFreq + "KHz");
		} else {
			tvBand.setText("");
			tvFreq.setText(mCanbusData.mCurFreq + "");
		}

		tvPreset.setText(" " + mCanbusData.mPreset);
		mPresetTotal.setText("" + mCanbusData.mPresetTotal);
		if (null != mCanbusData.mPresetList
				&& mCanbusData.mPresetList.size() > 0) {
			mSimAdapter = new SimpleAdapter(mActivity, mCanbusData.mPresetList,
					R.layout.frep_item, new String[] { "num", "freq" },
					new int[] { R.id.num, R.id.freq });
			mPresetList.setAdapter(mSimAdapter);
		}

		if (mCanbusData.mStateST == 1)
			tvST.setText("ON");
		else
			tvST.setText("OFF");

		if (mCanbusData.mStateScan == 1)
			tvSCANE.setText("ON");
		else
			tvSCANE.setText("OFF");

		if (mCanbusData.mStateFresh == 1)
			mStorageUpdate.setText(mActivity.getResources().getString(
					R.string.xbs_honda_radio_update));
		else
			mStorageUpdate.setText(mActivity.getResources().getString(
					R.string.xbs_honda_radio_update_completed));

		mStorageTotal.setText("" + mCanbusData.mStorageTotal);
		mStorageNumber.setText("" + mCanbusData.mStorageNumber);
	}

	@Override
	public void onClick(View view) {
		// TODO Auto-generated method stub
		byte[] data = new byte[4];
		data[0] = (byte) 0x83;
		data[1] = 0x02;
		data[2] = 0x00;
		data[3] = 0x00;
		switch (view.getId()) {
		case R.id.band_swich:
			data[2] = 0x01;
			break;
		case R.id.channel_next:
			data[2] = 0x02;
			break;
		case R.id.channel_prev:
			data[2] = 0x03;
			break;
		case R.id.seek_plus:
			data[2] = 0x04;
			break;
		case R.id.seek_sub:
			data[2] = 0x05;
			break;
		case R.id.channel:
			showSingleChoiceDialog(0x06);
			break;
		case R.id.radio_save:
			showSingleChoiceDialog(0x07);
			break;
		case R.id.bts_plus:
			data[2] = 0x08;
			break;

		case R.id.bts_sub:
			data[2] = 0x09;
			break;
		case R.id.scan:
			data[2] = 0x0a;
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24){
				data[3] = 0x01;
			}
			break;
		case R.id.storage:
			showSingleChoiceDialog(0x0b);
			break;
		case R.id.refresh:
			data[2] = 0x0c;
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24){
				data[3] = 0x01;
			}
			break;

		default:
			break;
		}
		if (mActivity.getCanService() != null) {
			mActivity.getCanService().getBaseDecorder()
					.sendCmdToCan(data, data.length);
		}
	}

	int yourChoice;
	String[] items;
	String title;
	byte[] data = new byte[4];

	private void showSingleChoiceDialog(int cmd) {
		data[0] = (byte) 0x83;
		data[1] = 0x02;
		data[2] = (byte) cmd;
		data[3] = 0x01;
		if (cmd == 0x06 || cmd == 0x07) {
			items = new String[mCanbusData.mPresetTotal];
			for (int i = 0; i < mCanbusData.mPresetTotal; i++) {
				items[i] = i + 1 + "";
			}
		} else {
			items = new String[mCanbusData.mStorageTotal];
			for (int i = 0; i < mCanbusData.mStorageTotal; i++) {
				items[i] = i + 1 + "";
			}
		}

		if (cmd == 0x06) {
			title = mActivity.getResources().getString(
					R.string.xbs_honda_radio_channel);
		} else if (cmd == 0x07) {
			title = mActivity.getResources().getString(
					R.string.xbs_honda_radio_save);
		} else {
			title = mActivity.getResources().getString(
					R.string.xbs_honda_radio_storage);
		}

		yourChoice = -1;
		AlertDialog.Builder singleChoiceDialog = new AlertDialog.Builder(
				mActivity);
		singleChoiceDialog.setTitle(title);
		singleChoiceDialog.setSingleChoiceItems(items, 0,
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						data[3] = (byte) (which + 1);
					}
				});
		singleChoiceDialog.setNegativeButton(mActivity.getResources()
				.getString(R.string.hw_bk_cancle),
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				});
		singleChoiceDialog.setPositiveButton(mActivity.getResources()
				.getString(R.string.hw_gm_sure),
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {

						if (mActivity.getCanService() != null) {
							mActivity.getCanService().getBaseDecorder()
									.sendCmdToCan(data, data.length);
						}
					}
				});
		singleChoiceDialog.show();
	}

}
