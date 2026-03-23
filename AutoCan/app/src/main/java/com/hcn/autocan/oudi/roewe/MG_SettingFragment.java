package com.hcn.autocan.oudi.roewe;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.oudi.byd.Byd_SettingAdapt;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class MG_SettingFragment extends BaseFragment implements Byd_SettingAdapt.OnSetTextListener {
	private CanbusData_MG mCanbusData=null;

	private ListView listView = null;
	private Byd_SettingAdapt adapter = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData = (CanbusData_MG)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
		adapter=new Byd_SettingAdapt(mCanbusData.list,mInflater);
		adapter.setOnSetTextListener(this);
		listView.setAdapter(adapter);
		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				onCreateDialog(adapter.getItem(position).index);
			}
		});
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			UpdateList();
		}
	}

	public void UpdateList() {
		
//		initData(null);
		adapter.notifyDataSetInvalidated();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSetUIType1 == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(Byd_SettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][mCanbusData.StringID]);
			try {
				v.mValue.setVisibility(View.VISIBLE);
                v.mValue.setText(mCanbusData.itemData[indexId][mCanbusData.Total + 1
                                    + mCanbusData.itemData[indexId][mCanbusData.CurSel]]);

			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}
	}

	protected Dialog onCreateDialog(final int id) {
		Dialog dialog = null;
		if (id < 0 || id >= mCanbusData.itemData.length) {
			return null;
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,
				AlertDialog.THEME_HOLO_DARK);
		builder.setIcon(android.R.drawable.ic_dialog_info);
		builder.setTitle(mCanbusData.itemData[id][mCanbusData.StringID]);
		final String[] strings = new String[mCanbusData.itemData[id][mCanbusData.Total]];
		for (int i = 0; i < mCanbusData.itemData[id][mCanbusData.Total]; i++) {
			strings[i] = getResources().getString(
					mCanbusData.itemData[id][mCanbusData.Total + 1 + i]);
		}

			builder.setSingleChoiceItems(strings,
					mCanbusData.itemData[id][mCanbusData.CurSel],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data = new byte[5];
								data[0] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
								data[1] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
								data[2] = (byte) mCanbusData.itemData[id][3];
								switch (id) {
								case 0:
								case 3:
									data[3] = 0x01;
									break;
								case 1:
								case 4:
									data[3] = 0x02;
									break;
								case 2:
								case 5:
									data[3] = 0x03;
									break;
								}
								data[4] = (byte) which;

								mActivity.getCanService().getBaseDecorder()
										.sendCmdToCan(data, data.length);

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

		return dialog;
	}
}
