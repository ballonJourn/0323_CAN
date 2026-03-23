package com.hcn.autocan.oudi.byd;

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

public class Byd_PmFragment extends BaseFragment implements Byd_SettingAdapt.OnSetTextListener {
	private CanbusData_Byd mCanbusData=null;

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
			mCanbusData = (CanbusData_Byd)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
		adapter=new Byd_SettingAdapt(mCanbusData.listPm,mInflater);
		adapter.setOnSetTextListener(this);
		listView.setAdapter(adapter);
		listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				int index = adapter.getItem(position).index;
				if(index == 0 || index == 1 || index == 2 || index == 7 || index == 8){
					onCreateDialog(index);
				}
				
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
		if (CanBaseData.CanSetUIType2 == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(Byd_SettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.pmData.length) {
			v.mTitle.setText(mCanbusData.pmData[indexId][mCanbusData.StringID]);
			try {

				if (mCanbusData.pmData[indexId][mCanbusData.DialogType] == 0) {
                    v.mValue.setVisibility(View.VISIBLE);
                    if(indexId == 10){
                    	v.mValue.setText(mCanbusData.pmOutsideData + "");
                    }else if(indexId == 11){
                    	v.mValue.setText(mCanbusData.pmInsideData + "");
                    }else{
                        v.mValue.setText(mCanbusData.pmData[indexId][mCanbusData.Total + 1
                                        + mCanbusData.pmData[indexId][mCanbusData.CurSel]]);
                    }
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
		if (id < 0 || id >= mCanbusData.pmData.length) {
			return null;
		}

		AlertDialog.Builder builder = new AlertDialog.Builder(mActivity,
				AlertDialog.THEME_HOLO_DARK);
		builder.setIcon(android.R.drawable.ic_dialog_info);
		builder.setTitle(mCanbusData.pmData[id][mCanbusData.StringID]);
		final String[] strings = new String[mCanbusData.pmData[id][mCanbusData.Total]];
		for (int i = 0; i < mCanbusData.pmData[id][mCanbusData.Total]; i++) {
			strings[i] = getResources().getString(
					mCanbusData.pmData[id][mCanbusData.Total + 1 + i]);
		}

		if (mCanbusData.pmData[id][3] == 0) {
			builder.setSingleChoiceItems(strings,
					mCanbusData.pmData[id][mCanbusData.CurSel],
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							if (mActivity.getCanService() != null) {
								byte[] data = new byte[4];
								data[0] = (byte) mCanbusData.pmData[id][mCanbusData.Param];
								data[1] = (byte) mCanbusData.pmData[id][mCanbusData.DataType];
								switch (id) {
								case 0:
									data[2] = (byte) (which << 5);
									break;
								case 1:
									data[2] = (byte) (which << 4);
									break;
								case 2:
									data[2] = (byte) (which << 3);
									break;
								case 7:
									data[2] = (byte) (which << 7);
									break;
								case 8:
									data[2] = (byte) (which << 6);
									break;

								}
								

								mActivity.getCanService().getBaseDecorder()
										.sendCmdToCan(data, data.length);

							}

							dialog.cancel();
						}
					});
		}else if(mCanbusData.pmData[id][3] == 1){
			builder.setPositiveButton(mCanbusData.pmData[id][8],
                    new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // // TODO Auto-generated method stub
                            if (mActivity.getCanService() != null) {
                            	byte[] data = new byte[4];
								data[0] = (byte) mCanbusData.pmData[id][mCanbusData.Param];
								data[1] = (byte) mCanbusData.pmData[id][mCanbusData.DataType];
								data[2] = (byte) id;
								data[3] = 0x01;
                                mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                            }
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
