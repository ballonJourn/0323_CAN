package com.hcn.autocan.hiworld.Nissan;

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

public class Nissan_HW_SettingFragment extends BaseFragment implements Nissan_HW_SettingAdapt.OnSetTextListener {
	private Nissan_HW_CanData cData_Nissan=null;

	private ListView listView = null;
	private Nissan_HW_SettingAdapt adapter = null;

	private SharedPreferencesUtil sp = null;
	private String keyLanguage = "nissan_language_key";
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			cData_Nissan = (Nissan_HW_CanData)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override 
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		sp = new SharedPreferencesUtil(mActivity);
		int value = (Integer) sp.get(keyLanguage, 1);
		cData_Nissan.itemData[cData_Nissan.Language][6] = value;
		
		if(cData_Nissan.m_bPanoramaInfo == 1){
			cData_Nissan.itemData[cData_Nissan.Camera][cData_Nissan.Display] = 1;
		}else{
			cData_Nissan.itemData[cData_Nissan.Camera][cData_Nissan.Display] = 0;
		}
		
		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < cData_Nissan.itemData.length; i++) {
			if (cData_Nissan.itemData[i][cData_Nissan.Display]==0x01) {
				SettingItem aItem = new SettingItem(
						cData_Nissan.itemData[i][cData_Nissan.StringID],
						cData_Nissan.itemData[i][cData_Nissan.Id]);
				list1.add(aItem);
			}
		}
		adapter=new Nissan_HW_SettingAdapt(list1,mInflater);
		adapter.setOnSetTextListener(this);
		listView.setAdapter(adapter);
		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				if (position == 0){
				    onCreateDialog(adapter.getItem(position).index);
				} else {
					sendCameraStatus();
				}
			}
		});
	}

	private void sendCameraStatus(){
		byte[] data = new byte[4];
		data[0] = (byte) 0x02;
		data[1] = (byte) 0xFD;
		data[2] = 0x01;
		data[3] = (byte) 0x00;

		mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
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
		
		int value = (Integer) sp.get(keyLanguage, 1);
		cData_Nissan.itemData[cData_Nissan.Language][6] = value;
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
	public void OnSetTextListen(Nissan_HW_SettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < cData_Nissan.itemData.length) {
			v.mTitle.setText(cData_Nissan.itemData[indexId][cData_Nissan.StringID]);
			try {
				if (cData_Nissan.itemData[indexId][cData_Nissan.DialogType] == 0) {
					v.mValue.setVisibility(View.VISIBLE);
					v.mValue.setText(cData_Nissan.itemData[indexId][cData_Nissan.Total + 1
							+ cData_Nissan.itemData[indexId][cData_Nissan.CurSel]]);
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
		if (id < 0 || id >= cData_Nissan.itemData.length) {
			return null;
		}

		//mCurDataIndex = id;
		switch (cData_Nissan.itemData[id][cData_Nissan.DialogType]) {
			case 0: {
				AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,AlertDialog.THEME_HOLO_DARK);
				builder.setIcon(android.R.drawable.ic_dialog_info);
				builder.setTitle(cData_Nissan.itemData[id][cData_Nissan.StringID]);
				final String[] strings = new String[cData_Nissan.itemData[id][cData_Nissan.Total]];
				for (int i = 0; i < cData_Nissan.itemData[id][cData_Nissan.Total]; i++) {
					strings[i] = getResources().getString(
							cData_Nissan.itemData[id][cData_Nissan.Total + 1 + i]);
				}

				builder.setSingleChoiceItems(strings,
						cData_Nissan.itemData[id][cData_Nissan.CurSel],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data = new byte[4];
								data[0] = (byte) cData_Nissan.itemData[id][cData_Nissan.DataType];
								data[1] = (byte) cData_Nissan.itemData[id][cData_Nissan.Param];
								data[2] = 0x01;
								data[3] = (byte) (which + 1);

								mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
								
								sp.put(keyLanguage, which);
								
								
								UpdateList();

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
			case 0x01: {//Factory reset
				AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),AlertDialog.THEME_HOLO_DARK);
				builder.setIcon(android.R.drawable.ic_dialog_alert);
				builder.setMessage(R.string.Doblo_ResetTip);
				builder.setPositiveButton(R.string.OK,
						new DialogInterface.OnClickListener() {

							@Override
							public void onClick(DialogInterface dialog, int which) {
								// // TODO Auto-generated method stub
								if (mActivity.getCanService() != null) {
									byte[] data=new byte[4];
									data[0]=(byte) cData_Nissan.itemData[id][cData_Nissan.DataType];
									data[1]=(byte) cData_Nissan.itemData[id][cData_Nissan.Param];
									data[2]=0x01;
									mActivity
											.getCanService()
											.getBaseDecorder().sendCmdToCan(data, data.length);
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
			}
			break;
		}
		return dialog;
	}
}
