package com.hcn.autocan.hiworld.baic.hs;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.hiworld.baic.CanbusData_Baic;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class Baic_HS_AirSettingFragment extends BaseFragment implements Baic_HS_SettingAdapt.OnSetTextListener {
	private CanbusData_Baic mCanbusData=null;

	private ListView listView = null;
	private Baic_HS_SettingAdapt adapter = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData = (CanbusData_Baic)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < mCanbusData.airItemData.length; i++) {
			if (mCanbusData.airItemData[i][mCanbusData.Display]==0x01) {
				SettingItem aItem = new SettingItem(
						mCanbusData.airItemData[i][mCanbusData.StringID],
						mCanbusData.airItemData[i][mCanbusData.Id]);
				list1.add(aItem);
			}
		}
		adapter=new Baic_HS_SettingAdapt(list1,mInflater);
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
		
		initData(null);
		//adapter.notifyDataSetInvalidated();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSetUIType2 == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(Baic_HS_SettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.airItemData.length) {
			v.mTitle.setText(mCanbusData.airItemData[indexId][mCanbusData.StringID]);
			try {
				if (mCanbusData.airItemData[indexId][mCanbusData.DialogType] == 0) {
					v.mValue.setVisibility(View.VISIBLE);
					v.mValue.setText(mCanbusData.airItemData[indexId][mCanbusData.Total + 1
							+ mCanbusData.airItemData[indexId][mCanbusData.CurSel]]);
				} else {
					v.mValue.setVisibility(View.GONE);
				}
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}
	}

	protected Dialog onCreateDialog(final int id) {
		Dialog dialog = null;
		if (id < 0 || id >= mCanbusData.airItemData.length) {
			return null;
		}

		//mCurDataIndex = id;
		switch (mCanbusData.airItemData[id][mCanbusData.DialogType]) {
			case 0:
			{
				AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,AlertDialog.THEME_HOLO_DARK);
				builder.setIcon(android.R.drawable.ic_dialog_info);
				builder.setTitle(mCanbusData.airItemData[id][mCanbusData.StringID]);
				final String[] strings = new String[mCanbusData.airItemData[id][mCanbusData.Total]];
				for (int i = 0; i < mCanbusData.airItemData[id][mCanbusData.Total]; i++) {
					strings[i] = getResources().getString(
							mCanbusData.airItemData[id][mCanbusData.Total + 1 + i]);
				}

				builder.setSingleChoiceItems(strings,
						mCanbusData.airItemData[id][mCanbusData.CurSel],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data = null;

								data = new byte[4];
								data[0] = (byte) mCanbusData.airItemData[id][mCanbusData.DataType];
								data[1] = (byte) mCanbusData.airItemData[id][mCanbusData.Param];
								data[2] = (byte) (id + 1);
								data[3] = (byte) which;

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
			}
			break;
		}
		return dialog;
	}
}
