package com.hcn.autocan.raise.MaxUs;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;
import com.hcn.util.SharedPreferencesUtil;

public class MAXUSSettingFragment extends BaseFragment implements MAXUSSettingAdapt.OnSetTextListener {
	private CanbusData_MAXUS mCanbusData=null;

	private ListView listView = null;
	private MAXUSSettingAdapt adapter = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData = (CanbusData_MAXUS)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < mCanbusData.itemData.length; i++) {
			if (mCanbusData.itemData[i][mCanbusData.Display]==0x01) {
				SettingItem aItem = new SettingItem(
						mCanbusData.itemData[i][mCanbusData.StringID],
						mCanbusData.itemData[i][mCanbusData.Id]);
				list1.add(aItem);
			}
		}
		adapter=new MAXUSSettingAdapt(list1,mInflater);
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
		adapter.notifyDataSetChanged();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSetUIType1 == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(MAXUSSettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][mCanbusData.StringID]);
			try {
				if (mCanbusData.itemData[indexId][mCanbusData.DialogType] == 0) {
					v.mValue.setVisibility(View.VISIBLE);
					v.mValue.setText(mCanbusData.itemData[indexId][mCanbusData.Total + 1
								+ mCanbusData.itemData[indexId][mCanbusData.CurSel]]);
				}
				else if(mCanbusData.itemData[indexId][mCanbusData.DialogType] == 6) {
					if(indexId == 9){
						v.mValue.setText(mCanbusData.itemData[9][6] +"KM/h");
					}
				}else {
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
		if (id < 0 || id >= mCanbusData.itemData.length) {
			return null;
		}

		//mCurDataIndex = id;
		switch (mCanbusData.itemData[id][mCanbusData.DialogType]) {
			case 0:
			case 1:
			case 2:
			case 3:
			case 4:
			case 5:
			{
				AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,AlertDialog.THEME_HOLO_DARK);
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
								byte[] data = new byte[4];
								data[0] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
								data[1] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
								data[2] = (byte) id;
								data[3] = (byte) which;
								
								mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);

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
			case 6:
				AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,AlertDialog.THEME_HOLO_DARK);
				builder.setIcon(android.R.drawable.ic_dialog_info);
				builder.setTitle(mCanbusData.itemData[id][mCanbusData.StringID]);

				final String[] strings = new String[39];
				for (int i = 0; i < 39; i++) {
					strings[i] = (30+i*5) + "KM/h";
				}

				builder.setSingleChoiceItems(strings,
						mCanbusData.itemData[id][mCanbusData.CurSel],
						new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int which) {
								if (mActivity.getCanService() != null) {
									byte[] data = new byte[4];
									data[0] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
									data[1] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
									data[2] = (byte) id;
									data[3] = (byte) (30+which*5);
									mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);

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
				break;
		}
		return dialog;
	}
}
