package com.hcn.autocan.oudi.jac.IEV6;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

import com.hcn.autocan.oudi.byd.Byd_SettingAdapt;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Jac_IEV6_SettingFragment extends BaseFragment implements Byd_SettingAdapt.OnSetTextListener, OnSeekBarChangeListener {
	private CanbusData_IEV6 mCanbusData=null;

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
			mCanbusData = (CanbusData_IEV6)mActivity.getCanService().getBaseDecorder().getCanbusData();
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
				int posId = adapter.getItem(position).index;
				if( posId == 0 || posId == 5 || posId == 6 || posId == 9){
					onCreateCustomDialog(posId);
				}else{
				    onCreateDialog(posId);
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
		if (CanBaseData.CanSetUIType1 == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(Byd_SettingAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][mCanbusData.StringID]);
			try {
				if(indexId == 0 || indexId == 5 || indexId == 6 || indexId == 9){
					v.mValue.setVisibility(View.VISIBLE);
					v.mValue.setText(""+mCanbusData.itemData[indexId][6]);
				}else{
				    v.mValue.setVisibility(View.VISIBLE);
                    v.mValue.setText(mCanbusData.itemData[indexId][mCanbusData.Total + 1
                                    + mCanbusData.itemData[indexId][mCanbusData.CurSel]]);
				}

			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
		}
	}

	private TextView seekBarValue;
	protected Dialog onCreateCustomDialog(final int id){
		Dialog dialog = null;
		if (id < 0 || id >= mCanbusData.itemData.length) {
			return null;
		}
		AlertDialog.Builder builder = new AlertDialog.Builder(mActivity, AlertDialog.THEME_HOLO_DARK);
		builder.setIcon(android.R.drawable.ic_dialog_info);
		builder.setTitle(mCanbusData.itemData[id][mCanbusData.StringID]);
		View view = mActivity.getLayoutInflater().inflate(R.layout.oudi_custom_dialog, null);
		final SeekBar seekBar = (SeekBar) view.findViewById(R.id.seekBar);
		seekBarValue = (TextView) view.findViewById(R.id.seekBarValue);
		seekBarValue.setText(""+mCanbusData.itemData[id][6]);
		seekBar.setMax(mCanbusData.itemData[id][7]);
		seekBar.setProgress(mCanbusData.itemData[id][6]);
		seekBar.setOnSeekBarChangeListener(this);
		builder.setPositiveButton(R.string.ok, new OnClickListener() {
			
			@Override
			public void onClick(DialogInterface arg0, int arg1) {
				// TODO Auto-generated method stub
				Log.e("SeekBarValue", "value:"+seekBar.getProgress());
				byte[] data = new byte[4];
				data[0] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
				data[1] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
				data[2] = (byte) mCanbusData.itemData[id][3];
				data[3] = (byte) seekBar.getProgress();

				mActivity.getCanService().getBaseDecorder()
						.sendCmdToCan(data, data.length);
			}
		});
		builder.setNegativeButton(R.string.Cancel, new OnClickListener() {
			
			@Override
			public void onClick(DialogInterface arg0, int arg1) {
				// TODO Auto-generated method stub
				
			}
		});
		builder.setView(view);
		builder.show();
		return dialog;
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
								byte[] data = new byte[4];
								data[0] = (byte) mCanbusData.itemData[id][mCanbusData.Param];
								data[1] = (byte) mCanbusData.itemData[id][mCanbusData.DataType];
								data[2] = (byte) mCanbusData.itemData[id][3];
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

		return dialog;
	}

	@Override
	public void onProgressChanged(SeekBar view, int arg1, boolean arg2) {
		// TODO Auto-generated method stub
		seekBarValue.setText(""+view.getProgress());
	}

	@Override
	public void onStartTrackingTouch(SeekBar arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onStopTrackingTouch(SeekBar arg0) {
		// TODO Auto-generated method stub
		
	}
}
