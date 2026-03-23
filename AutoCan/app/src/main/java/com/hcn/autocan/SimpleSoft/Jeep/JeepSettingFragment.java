package com.hcn.autocan.SimpleSoft.Jeep;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.SettingItem;

import java.util.ArrayList;
import java.util.List;

public class JeepSettingFragment extends BaseFragment implements
		JeepSettingAdapt.OnSetTextListener, JeepSettingAdapt.OnBtnClickListener {

	public CanbusData_Jeep mCanbusData = null;
	public ListView listView = null;
	public JeepSettingAdapt adapter = null;

	private int mCurDataIndex = 0;

	AlertDialog.Builder mBuilder = null;

	// {唯一序号，单行名称,是否存在，dialog类型，协议发送data
	// Type0x8a，指令，当前数值，总共数值，各个数值对应的string。。。。}
	private final int guizhe_Id = 0;
	private final int guizhe_name = 1;
	private final int guizhe_have = 2;
	private final int guizhe_dialog = 3;
	private final int guizhe_data = 5;
	private final int guizhe_cur_num = 6;
	private final int guizhe_total_num = 7;

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			mCanbusData = (CanbusData_Jeep) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();

            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Jeep_Renegade) {// 隐藏不需要的设置项
                mCanbusData.itemData[mCanbusData.IlluminationOnApproach][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.HeadlightsWithWipers][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.MirrorDimmer][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.AutoDimHighBeams][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.JeepFirstPressKeyUnlock][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.AutoClose][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.SmartKeyPersonalization][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.PowerLifegateAlert][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.ElectricTailgateAlert][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.EngineOffPowerDelay][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.SeatsConvenient][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.AutoHeatSeat][guizhe_have] = 0;

                mCanbusData.itemData[mCanbusData.ParkSense][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.FrontParkSenseVol][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.RearParkSenseVol][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.RearParkSenseBraking][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.CameraFixedGuidelines][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.HillStartAssist][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.LaneSenseWarning][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.LaneSenseStrength][guizhe_have] = 0;

                mCanbusData.itemData[mCanbusData.ForwardCollisionWarning][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.ForwardCollisionWarningActiveBraking][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.BlindSpotAlert][guizhe_have] = 0;
                mCanbusData.itemData[mCanbusData.RearviewMirror][guizhe_have] = 0;
            }

			List<SettingItem> list1 = new ArrayList<SettingItem>();
			for (int i = 0; i < mCanbusData.itemData.length; i++) {
                if (mCanbusData.itemData[i][guizhe_have] != 0) {
                    SettingItem aItem = new SettingItem(
                            mCanbusData.itemData[i][guizhe_name],
                            mCanbusData.itemData[i][guizhe_Id]);
                    list1.add(aItem);
                }
			}
			adapter = new JeepSettingAdapt(list1, mInflater);
			adapter.setBtnClickListen(this);
			adapter.setOnSetTextListener(this);
			listView = findViewById(R.id.kmrcansetlistView);
			if (listView != null) {
				listView.setAdapter(adapter);
				listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
					@Override
					public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
						onCreateDialog(adapter.getItem(position).index);
					}
				});
			}
		}
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.doblo15setting;
	}

	void updataUI() {
		if (adapter != null) {
			adapter.notifyDataSetChanged();
		}
	}

	@Override
	public void OnSetTextListen(JeepSettingAdapt.AdapterViewHolder v, int indexId) {
		// TODO Auto-generated method stub
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][guizhe_name]);
			try {
                v.mValue
                        .setText(mCanbusData.itemData[indexId][guizhe_total_num
                                + 1
                                + mCanbusData.itemData[indexId][guizhe_cur_num]]);
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}
	}

	@Override
	public void OnBtnClickListen(int id) {
		// TODO Auto-generated method stub
		onCreateDialog(id);
	}

	protected Dialog onCreateDialog(int id) {
		Dialog dialog = null;
		if (id < 0 || id >= mCanbusData.itemData.length) {
			return null;
		}

		mCurDataIndex = id;
		switch (mCanbusData.itemData[id][guizhe_dialog]) {
		case 0: {
			AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
			builder.setTitle(mCanbusData.itemData[id][guizhe_name]);
			final String[] strings = new String[mCanbusData.itemData[id][guizhe_total_num]];
			for (int i = 0; i < mCanbusData.itemData[id][guizhe_total_num]; i++) {
				strings[i] = getResources().getString(
						mCanbusData.itemData[id][guizhe_total_num + 1 + i]);
			}

			builder.setSingleChoiceItems(strings,
					mCanbusData.itemData[id][guizhe_cur_num],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mCurDataIndex == mCanbusData.Language) {
								which = which + 1;
							}else if (mCurDataIndex == mCanbusData.HeadlightOffDelay
									||mCurDataIndex == mCanbusData.IlluminationOnApproach
									||mCurDataIndex == mCanbusData.EngineOffHeadlightOffDelay){
								switch (which){
									case 1:
										which=30;
										break;
									case 2:
										which=60;
										break;
									case 3:
										which=90;
										break;
								}
							}else if (mCurDataIndex == mCanbusData.EngineOffPowerDelay){
								switch (which){
									case 1:
										which=3;
										break;
									case 2:
										which=20;
										break;
									case 3:
										which=40;
										break;
								}
							}else if (mCurDataIndex == mCanbusData.HeadlightSensitivity){
								which=which+1;
							}
							if (mActivity.getCanService() != null) {
								mActivity
										.getCanService()
										.getBaseDecorder()
										.SendData(
												CanDataBaseDecorder.canBusSendSetData,
												mCanbusData.itemData[mCurDataIndex][guizhe_data],
												which);
							}

							dialog.cancel();
						}
					});
			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {

						}
					});
			builder.show();
		}
			break;
		case 0x01: {
			AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
			builder.setMessage(R.string.JeepBrakeServiceTip);
			builder.setPositiveButton(R.string.OK,
					new DialogInterface.OnClickListener() {

						@Override
						public void onClick(DialogInterface dialog, int which) {
							// TODO Auto-generated method stub
							if (mActivity.getCanService() != null) {
								byte[] data={(byte)0xC6,0x02,(byte)0xC0,0x01};
								mActivity.getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
							}						
						}
					});

			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data={(byte)0xC6,0x02,(byte)0xC0,0x00};
								mActivity.getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
							}
						}
					});
			builder.show();
			break;
		}
		}
		return dialog;
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			updataUI();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanbusData_Jeep.CanSetUIType1 == type) {
			updataUI();
		}
	}
}
