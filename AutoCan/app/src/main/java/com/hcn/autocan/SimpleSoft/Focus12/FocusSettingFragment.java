package com.hcn.autocan.SimpleSoft.Focus12;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.ListView;

import com.hcn.autocan.SimpleSoft.Focus12.FocusSettingAdap.OnBtnClickListener;
import com.hcn.autocan.SimpleSoft.Focus12.FocusSettingAdap.OnSetTextListener;
import com.hcn.autocan.SimpleSoft.Focus12.FocusSettingAdap.SettingHoldEx;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.SettingItem;

public class FocusSettingFragment extends BaseFragment implements
		OnSetTextListener, OnBtnClickListener {

	public CanbusData_Focus mCanbusData = null;
	public ListView listView = null;
	public FocusSettingAdap adapter = null;

	public boolean bDownLast = false;
	public boolean bUplast = false;
	private int mCurDataIndex = 0;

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
			mCanbusData = (CanbusData_Focus) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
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

		adapter = new FocusSettingAdap(list1, mInflater);
		adapter.setBtnClickListen(this);
		adapter.setOnSetTextListener(FocusSettingFragment.this);
		listView = findViewById(R.id.kmrcansetlistView);
		if (listView != null) {
			listView.setAdapter(adapter);
		}

	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			byte[] data=new byte[4];
			data[0]=(byte) 0x90;
			data[1]=(byte) 0x02;
			data[2]=(byte) 0x24;
			data[3]=(byte) 0x00;
			mActivity
					.getCanService()
					.getBaseDecorder()
					.sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void OnSetTextListen(SettingHoldEx v, int indexId) {
		// TODO Auto-generated method stub
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.button.setText(mCanbusData.itemData[indexId][guizhe_name]);
			v.button.setTextColor(getResources().getColorStateList(
					R.color.button_text_color_n));
			try {

				if (mCanbusData.itemData[indexId][guizhe_dialog] == 0) {
					v.textView
							.setText(mCanbusData.itemData[indexId][guizhe_total_num
									+ 1
									+ mCanbusData.itemData[indexId][guizhe_cur_num]]);
				} else {
					v.textView.setText("");
				}

				// }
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
							if (mCanbusData.Language==mCurDataIndex) {
								which=which+0x02;
							}else if (mCanbusData.DistanceUnit==mCurDataIndex) {
								if (which==0x00) {
									which=0x0e;
								}else if (which==0x01) {
									which=0x0f;
								}
							}else if (mCanbusData.Brightness==mCurDataIndex) {
								if (which==0x00) {
									which=0x10;
								}else if (which==0x01) {
									which=0x11;
								}
							}else if (mCanbusData.TractionControlSystem==mCurDataIndex) {
								if (which==0x00) {
									which=0x02;
								}else if (which==0x01) {
									which=0x01;
								}
							}else if (mCanbusData.Corneringlight==mCurDataIndex) {
								if (which==0x00) {
									which=0x03;
								}else if (which==0x01) {
									which=0x04;
								}
							}else if (mCanbusData.Informationtone==mCurDataIndex) {
								if (which==0x00) {
									which=0x05;
								}else if (which==0x01) {
									which=0x06;
								}
							}else if (mCanbusData.WarningTone==mCurDataIndex) {
								if (which==0x00) {
									which=0x07;
								}else if (which==0x01) {
									which=0x08;
								}
							}else if (mCanbusData.WarningToneMode==mCurDataIndex) {
								which=which+0x09;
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
			builder.setMessage(R.string.Doblo_ResetTip);
			builder.setPositiveButton(R.string.OK,
					new DialogInterface.OnClickListener() {

						@Override
						public void onClick(DialogInterface dialog, int which) {
							// TODO Auto-generated method stub
							if (mActivity.getCanService() != null) {
								mActivity
										.getCanService()
										.getBaseDecorder()
										.SendData(
												CanDataBaseDecorder.canBusSendSetData,
												mCanbusData.itemData[mCurDataIndex][guizhe_data],
												0x01);

							}
						}
					});

			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {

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
			UpdataUI();
		}
	}

	public void UpdataUI() {
		if (adapter != null) {
			adapter.notifyDataSetChanged();
		}
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.doblo15setting;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSetUIType1 == type) {
			UpdataUI();
		}else if (CanBaseData.OutdoorTempType == type){//更新温度单位
            UpdataUI();
        }
	}

}
