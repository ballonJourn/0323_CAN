package com.hcn.autocan.hiworld.Roewe;

import java.util.ArrayList;
import java.util.List;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class RoeweSettingFragment extends BaseFragment implements RoeweSettingAdapt.OnSetTextListener {
	private CanbusData_Roewe mCanbusData=null;

	private ListView listView = null;
	private RoeweSettingAdapt adapter = null;

	private String key_language = "roewe_language_key";
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData = (CanbusData_Roewe)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		int value = (Integer) CanApp.GetInstance().GetSharedPreference().get(key_language, 1);
		mCanbusData.itemData[mCanbusData.Language][6] = value;
		
		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < mCanbusData.itemData.length; i++) {
			if (mCanbusData.itemData[i][mCanbusData.Display]==0x01) {
				SettingItem aItem = new SettingItem(
						mCanbusData.itemData[i][mCanbusData.StringID],
						mCanbusData.itemData[i][mCanbusData.Id]);
				list1.add(aItem);
			}
		}
		adapter=new RoeweSettingAdapt(list1,mInflater);
		adapter.setOnSetTextListener(this);
		listView.setAdapter(adapter);
		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view,
					int position, long id) {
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
	public void OnSetTextListen(RoeweSettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][mCanbusData.StringID]);
			try {
				if (mCanbusData.itemData[indexId][mCanbusData.DialogType] == 0) {
					v.mValue.setVisibility(View.VISIBLE);
					v.mValue.setText(mCanbusData.itemData[indexId][mCanbusData.Total + 1
							+ mCanbusData.itemData[indexId][mCanbusData.CurSel]]);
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

		if(id == 15){
			builder.setPositiveButton(R.string.confirm_restore, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						byte[] data = new byte[4];
						data[0] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
						data[1] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
						data[2] = (byte) 0xAA;
						data[3] = 0x01;
						mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
					}
				});
		} else {
			builder.setSingleChoiceItems(strings,
					mCanbusData.itemData[id][mCanbusData.CurSel],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data = new byte[6];
								data[0] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
								data[1] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
								switch (id) {
								case 0: data[2] = 0x03; break;
								case 1: data[2] = 0x04; break;
								case 2: data[2] = 0x05; break;
								case 3: data[2] = 0x01; break;
								case 4: data[2] = 0x09; break;
								case 5: data[2] = 0x06; break;
								case 6: data[2] = 0x07; break;
								case 7: data[2] = 0x08; break;
								case 8: data[2] = 0x02; break;
								case 9: data[2] = 0x0A; break;
								case 10: data[2] = 0x20; break;
								case 11: data[2] = 0x12; break;
								case 12: data[2] = 0x3A; break;
								case 13: data[2] = 0x3B; break;
								case 14: data[2] = (byte) 0xA9; break;
								case 16: data[2] = 0x0E; break;// 转向手感
								case 17: data[2] = (byte) 0x0D; break;
								case 18: data[2] = (byte) 0x0B; break;
								case 19: data[2] = (byte) 0x0C; break;
								case 20: data[2] = 0x01; break;
								case 21: data[2] = 0x3C; break;	//后视镜折叠
								case 22: data[2] = 0x3D; break;	//自动落锁
								}
								if(id == 20){
									data[3] = (byte) (which +1);
									CanApp.GetInstance().GetSharedPreference().put(key_language, which);
									mCanbusData.itemData[mCanbusData.Language][6] = which;
									UpdateList();
								}else{
									data[3] = (byte) which;
								}

									data[4] = (byte) 0xFF;
									data[5] = (byte) 0xFF;
								 if(id==20){
									 mActivity.getCanService().getBaseDecorder()
											 .sendCmdToCan(data, 4);
								 }else {
									 mActivity.getCanService().getBaseDecorder()
											 .sendCmdToCan(data, data.length);
								 }

							}

							dialog.cancel();
						}
					});
		}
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
