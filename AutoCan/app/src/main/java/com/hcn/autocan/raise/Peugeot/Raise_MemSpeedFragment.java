/**
 * 
 */
package com.hcn.autocan.raise.Peugeot;

import java.util.ArrayList;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.peugeot.ISpeedItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.NumberPicker;
import android.widget.NumberPicker.OnValueChangeListener;
import android.widget.TextView;

/**
 * @author lhr 2018-09-18
 * 
 *         在该界面不刷UI 后台才刷UI
 */
public class Raise_MemSpeedFragment extends BaseFragment implements
		OnClickListener {

	private String TAG = MyContants.TAG + "speedFragment->";
	private Button btn_mem_reset;
	private Button btn_mem_set;
	private Button btn_cru_set;
	private Button btn_speed_limit;

	private TextView tv_mem6;

	private CheckBox ckb_mem1;
	private CheckBox ckb_mem2;
	private CheckBox ckb_mem3;
	private CheckBox ckb_mem4;
	private CheckBox ckb_mem5;
	private CheckBox ckb_mem6;
	private CheckBox ckb_on_off;

	private NumberPicker num_pk_mem1;
	private NumberPicker num_pk_mem2;
	private NumberPicker num_pk_mem3;
	private NumberPicker num_pk_mem4;
	private NumberPicker num_pk_mem5;
	private NumberPicker num_pk_mem6;
	private int checkFunc;
	private CanDataBaseDecorder myDecoder;
	private CanBusDataRaise_Peugeot mCanbusData;

	int mem_speed1 = 0;
	int mem_speed2 = 0;
	int mem_speed3 = 0;
	int mem_speed4 = 0;
	int mem_speed5 = 0;
	int mem_speed6 = 0;

	boolean mem_check1 = false;
	boolean mem_check2 = false;
	boolean mem_check3 = false;
	boolean mem_check4 = false;
	boolean mem_check5 = false;
	boolean mem_check6 = false;
	boolean on_off = false;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder();
		mCanbusData = (CanBusDataRaise_Peugeot) myDecoder.getCanbusData();
		return R.layout.raise_speed_setting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		ckb_on_off = (CheckBox) findViewById(R.id.ckb_on_off);
		num_pk_mem1 = (NumberPicker) findViewById(R.id.num_pk_mem1);
		num_pk_mem2 = (NumberPicker) findViewById(R.id.num_pk_mem2);
		num_pk_mem3 = (NumberPicker) findViewById(R.id.num_pk_mem3);
		num_pk_mem4 = (NumberPicker) findViewById(R.id.num_pk_mem4);
		num_pk_mem5 = (NumberPicker) findViewById(R.id.num_pk_mem5);
		num_pk_mem6 = (NumberPicker) findViewById(R.id.num_pk_mem6);

		ckb_mem1 = (CheckBox) findViewById(R.id.ckb_mem1);
		ckb_mem2 = (CheckBox) findViewById(R.id.ckb_mem2);
		ckb_mem3 = (CheckBox) findViewById(R.id.ckb_mem3);
		ckb_mem4 = (CheckBox) findViewById(R.id.ckb_mem4);
		ckb_mem5 = (CheckBox) findViewById(R.id.ckb_mem5);
		ckb_mem6 = (CheckBox) findViewById(R.id.ckb_mem6);

		btn_mem_reset = (Button) findViewById(R.id.btn_mem_reset);
		btn_mem_set = (Button) findViewById(R.id.btn_mem_set);
		btn_cru_set = (Button) findViewById(R.id.btn_cru_set);
		btn_speed_limit = (Button) findViewById(R.id.btn_speed_limit);
		tv_mem6 = (TextView) findViewById(R.id.tv_mem6);

		btn_mem_reset.setOnClickListener(this);
		btn_mem_set.setOnClickListener(this);
		btn_cru_set.setOnClickListener(this);
		btn_speed_limit.setOnClickListener(this);

		num_pk_mem1.setMaxValue(255);
		num_pk_mem1.setMinValue(0);
		num_pk_mem2.setMaxValue(255);
		num_pk_mem2.setMinValue(0);
		num_pk_mem3.setMaxValue(255);
		num_pk_mem3.setMinValue(0);
		num_pk_mem4.setMaxValue(255);
		num_pk_mem4.setMinValue(0);
		num_pk_mem5.setMaxValue(255);
		num_pk_mem5.setMinValue(0);
		num_pk_mem6.setMaxValue(255);
		num_pk_mem6.setMinValue(0);
		
		if (AutoCanBusType.eCBT_RAISE_Peugeot2008 == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_DS5LS == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_C4L == CanApp.getCanBusType()) {
			btn_mem_set.setVisibility(View.VISIBLE);
			btn_cru_set.setVisibility(View.GONE);
			btn_speed_limit.setVisibility(View.GONE);
		} else if (AutoCanBusType.eCBT_RAISE_14Peugeot408 == CanApp
				.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_19Peugeot408 == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_shijia == CanApp.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_16Peugeot308 == CanApp
						.getCanBusType()
				|| AutoCanBusType.eCBT_RAISE_Peugeot4008 == CanApp
						.getCanBusType()
				||AutoCanBusType.eCBT_RAISE_Peugeot508L == CanApp.getCanBusType()) {
			mCanbusData.setSpeed_status(1);
			btn_mem_set.setVisibility(View.GONE);
			btn_cru_set.setVisibility(View.VISIBLE);
			btn_speed_limit.setVisibility(View.VISIBLE);
		}
		textColor();
		updateUI();

		num_pk_mem1.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed1 = newVal;
				sendInfoToCan();
			}
		});
		num_pk_mem2.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed2 = newVal;
				sendInfoToCan();
			}
		});
		num_pk_mem3.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed3 = newVal;
				sendInfoToCan();
			}
		});
		num_pk_mem4.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed4 = newVal;
				sendInfoToCan();
			}
		});
		num_pk_mem5.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed5 = newVal;
				sendInfoToCan();
			}
		});
		num_pk_mem6.setOnValueChangedListener(new OnValueChangeListener() {

			@Override
			public void onValueChange(NumberPicker picker, int oldVal,
					int newVal) {
				// TODO Auto-generated method stub
				mem_speed6 = newVal;
				sendInfoToCan();
			}
		});

		ckb_mem1.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check1 = isChecked;
				// true bit6 置1 .false bit6 置0
				sendInfoToCan();
			}
		});
		ckb_mem2.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check2 = isChecked;

				sendInfoToCan();
			}
		});

		ckb_mem3.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check3 = isChecked;

				sendInfoToCan();
			}
		});
		ckb_mem4.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check4 = isChecked;

				sendInfoToCan();
			}
		});
		ckb_mem5.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check5 = isChecked;
				sendInfoToCan();
			}
		});
		ckb_mem6.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				mem_check6 = isChecked;
				if (isChecked) {
					checkFunc = checkFunc | 0x02;
				} else {
					checkFunc = checkFunc & 0xFD;
				}
				sendInfoToCan();
			}
		});

		ckb_on_off.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView,
					boolean isChecked) {
				// TODO Auto-generated method stub
				on_off = isChecked;
				sendInfoToCan();
			}
		});
	}

	void sendInfoToCan() {
		if (mCanbusData.getSpeed_status() == 0) {
			sendMenToCan();
		} else if (mCanbusData.getSpeed_status() == 1) {
			sendCruToCan();
		} else {
			sendLimitToCan();
		}
	}

	void sendMenToCan() {
		byte memArray[] = new byte[8];
		memArray[0] = 0x09;
		memArray[1] = (byte) 0x88;
		checkBoxInfo();
		memArray[2] = (byte) checkFunc;
		memArray[3] = (byte) num_pk_mem1.getValue();
		memArray[4] = (byte) num_pk_mem2.getValue();
		memArray[5] = (byte) num_pk_mem3.getValue();
		memArray[6] = (byte) num_pk_mem4.getValue();
		memArray[7] = (byte) num_pk_mem5.getValue();
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(memArray, memArray.length);
	}

	void checkBoxInfo() {
		if (ckb_on_off.isChecked()) {
			checkFunc = checkFunc | 0x40;
			checkFunc = checkFunc & 0x7F;
		} else {
			checkFunc = checkFunc & 0xBF;
		}

		if (ckb_mem1.isChecked()) {
			checkFunc = checkFunc | 0x20;
		} else {
			checkFunc = checkFunc & 0xDF;
		}

		if (ckb_mem2.isChecked()) {
			checkFunc = checkFunc | 0x10;
		} else {
			checkFunc = checkFunc & 0xEF;
		}

		if (ckb_mem3.isChecked()) {
			checkFunc = checkFunc | 0x08;
		} else {
			checkFunc = checkFunc & 0xF7;
		}

		if (ckb_mem4.isChecked()) {
			checkFunc = checkFunc | 0x04;
		} else {
			checkFunc = checkFunc & 0xFB;
		}

		if (ckb_mem5.isChecked()) {
			checkFunc = checkFunc | 0x02;
		} else {
			checkFunc = checkFunc & 0xFD;
		}
	}

	void sendCruToCan() {
		byte memArray[] = new byte[9];
		memArray[0] = 0x0A;
		memArray[1] = (byte) 0x89;
		checkFunc = 5 << 4;
		memArray[2] = (byte) checkFunc;
		memArray[3] = (byte) num_pk_mem1.getValue();
		memArray[4] = (byte) num_pk_mem2.getValue();
		memArray[5] = (byte) num_pk_mem3.getValue();
		memArray[6] = (byte) num_pk_mem4.getValue();
		memArray[7] = (byte) num_pk_mem5.getValue();
		memArray[8] = (byte) num_pk_mem6.getValue();
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(memArray, memArray.length);
	}

	void sendLimitToCan() {
		byte memArray[] = new byte[9];
		memArray[0] = 0x0A;
		memArray[1] = (byte) 0x89;
		checkFunc = 9 << 4;
		memArray[2] = (byte) checkFunc;
		memArray[3] = (byte) num_pk_mem1.getValue();
		memArray[4] = (byte) num_pk_mem2.getValue();
		memArray[5] = (byte) num_pk_mem3.getValue();
		memArray[6] = (byte) num_pk_mem4.getValue();
		memArray[7] = (byte) num_pk_mem5.getValue();
		memArray[8] = (byte) num_pk_mem6.getValue();
		mActivity.getCanService().getBaseDecorder().sendCmdToCan(memArray, memArray.length);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		updateUI();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(CanBaseData.CanSpeedType==type){
			updateUI();
		}
	}

	// 后台才刷新接收到数据的 UI
	public void updateUI() {
		if (mCanbusData.getSpeedList() == null) {
			return;
		}
		int index = -1;
		if (mCanbusData.getSpeed_status() == 0) {
			ckb_on_off.setChecked(mCanbusData.isMem_start());

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[0]);
			Log.i(TAG, "index " + index);

			if (index != -1) {
				num_pk_mem1.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem1.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());

				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem1.setValue(97);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[1]);
			if (index != -1) {
				num_pk_mem2.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem2.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem2.setValue(57);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[2]);
			if (index != -1) {
				num_pk_mem3.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem3.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem3.setValue(69);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[3]);
			if (index != -1) {
				num_pk_mem4.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem4.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem4.setValue(101);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[4]);
			if (index != -1) {
				num_pk_mem5.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem5.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem5.setValue(96);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getMemSpeedTitle()[5]);
			if (index != -1) {
				num_pk_mem6.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem6.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem6.setValue(70);
			}
		} else if (mCanbusData.getSpeed_status() == 1) {
			// 97 57 69 101 96 70
			ckb_on_off.setChecked(mCanbusData.isCru_start());
			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[0]);
			if (index != -1) {
				num_pk_mem1.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem1.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem1.setValue(97);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[1]);
			if (index != -1) {
				num_pk_mem2.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem2.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem2.setValue(57);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[2]);
			if (index != -1) {
				num_pk_mem3.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem3.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem3.setValue(69);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[3]);
			if (index != -1) {
				num_pk_mem4.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem4.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem4.setValue(101);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[4]);
			if (index != -1) {
				num_pk_mem5.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem5.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem5.setValue(96);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getCruSpeedTitle()[5]);
			if (index != -1) {
				num_pk_mem6.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem6.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem6.setValue(70);
			}

		} else {
			ckb_on_off.setChecked(mCanbusData.isCru_start());
			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[0]);
			if (index != -1) {
				num_pk_mem1.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem1.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem1.setValue(97);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[1]);
			if (index != -1) {
				num_pk_mem2.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem2.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem2.setValue(57);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[2]);
			if (index != -1) {
				num_pk_mem3.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem3.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem3.setValue(69);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[3]);
			if (index != -1) {
				num_pk_mem4.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem4.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem4.setValue(101);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[4]);
			if (index != -1) {
				num_pk_mem5.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem5.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem5.setValue(96);
			}

			index = findIndex(mCanbusData.getSpeedList(),
					mCanbusData.getSpeedLimitTitle()[5]);
			if (index != -1) {
				num_pk_mem6.setValue(mCanbusData.getSpeedList().get(index)
						.getVaule());
				ckb_mem6.setChecked(mCanbusData.getSpeedList().get(index)
						.getChecked());
				index = -1; // 使用之后 重置为-1
			} else {
				num_pk_mem6.setValue(70);
			}
		}
	}

	byte cmdArray[];

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch (v.getId()) {
		case R.id.btn_mem_reset:
			// 区分是 记忆速度 还是巡航速度
			// if(mCanbusData.getSpeedList()==null)
			// return;

			if (mCanbusData.getSpeed_status() == 0) {

				int index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[0]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem1.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem1.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[1]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem2.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem2.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[2]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem3.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem3.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[3]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem4.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem4.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[4]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem5.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem5.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getMemSpeedTitle()[5]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem6.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem6.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				cmdArray = new byte[8];
				cmdArray[0] = 0x09;
				cmdArray[1] = (byte) 0x88;
				checkBoxInfo();
				checkFunc = checkFunc | 0x80;
				checkFunc = checkFunc & 0xBF;
				cmdArray[2] = (byte) checkFunc;
				cmdArray[3] = (byte) num_pk_mem1.getValue();
				cmdArray[4] = (byte) num_pk_mem2.getValue();
				cmdArray[5] = (byte) num_pk_mem3.getValue();
				cmdArray[6] = (byte) num_pk_mem4.getValue();
				cmdArray[7] = (byte) num_pk_mem5.getValue();
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdArray, cmdArray.length);
			} else {
				int index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[0]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem1.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem1.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[1]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem2.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem2.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[2]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem3.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem3.isChecked());
					index = -1; // 使用之后 重置为-1
				}

				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[3]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem4.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem4.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[4]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem5.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem5.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				index = findIndex(mCanbusData.getSpeedList(),
						mCanbusData.getCruSpeedTitle()[5]);
				if (index != -1) {
					mCanbusData.getSpeedList().get(index)
							.setValue(num_pk_mem6.getValue());
					mCanbusData.getSpeedList().get(index)
							.setChecked(ckb_mem6.isChecked());
					index = -1; // 使用之后 重置为-1
				}
				cmdArray = new byte[9];
				cmdArray[0] = 0x0A;
				cmdArray[1] = (byte) 0x89;
				if (mCanbusData.getSpeed_status() == 1) {
					checkFunc = 0x06 << 4;
				} else {
					checkFunc = 0x0A << 4;
				}
				cmdArray[2] = (byte) checkFunc;
				cmdArray[3] = (byte) num_pk_mem1.getValue();
				cmdArray[4] = (byte) num_pk_mem2.getValue();
				cmdArray[5] = (byte) num_pk_mem3.getValue();
				cmdArray[6] = (byte) num_pk_mem4.getValue();
				cmdArray[7] = (byte) num_pk_mem5.getValue();
				cmdArray[8] = (byte) num_pk_mem6.getValue();
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdArray, cmdArray.length);
			}

			cmdArray = null;
			break;
		case R.id.btn_mem_set:
			// 刷记忆速度
			mCanbusData.setSpeed_status(0);
			textColor();
			updateUI();
			break;
		case R.id.btn_cru_set:
			// 刷巡航速度
			mCanbusData.setSpeed_status(1);
			textColor();
			updateUI();
			break;
		case R.id.btn_speed_limit:
			// 刷巡航速度
			mCanbusData.setSpeed_status(2);
			textColor();
			updateUI();
			break;
		}
	}

	public void textColor() {
		if (mCanbusData.getSpeed_status() == 0) {
			btn_mem_set.setTextColor(Color.BLUE);
			btn_cru_set.setTextColor(Color.WHITE);
			btn_speed_limit.setTextColor(Color.WHITE);
			num_pk_mem6.setVisibility(View.GONE);
			ckb_mem6.setVisibility(View.GONE);
			tv_mem6.setVisibility(View.GONE);
			ckb_mem1.setVisibility(View.VISIBLE);
			ckb_mem2.setVisibility(View.VISIBLE);
			ckb_mem3.setVisibility(View.VISIBLE);
			ckb_mem4.setVisibility(View.VISIBLE);
			ckb_mem5.setVisibility(View.VISIBLE);
			ckb_on_off.setVisibility(View.VISIBLE);
		} else if (mCanbusData.getSpeed_status() == 1) {
			btn_mem_set.setTextColor(Color.WHITE);
			btn_cru_set.setTextColor(Color.BLUE);
			btn_speed_limit.setTextColor(Color.WHITE);
			num_pk_mem6.setVisibility(View.VISIBLE);
			ckb_mem6.setVisibility(View.VISIBLE);
			tv_mem6.setVisibility(View.VISIBLE);
			ckb_mem1.setVisibility(View.GONE);
			ckb_mem2.setVisibility(View.GONE);
			ckb_mem3.setVisibility(View.GONE);
			ckb_mem4.setVisibility(View.GONE);
			ckb_mem5.setVisibility(View.GONE);
			ckb_mem6.setVisibility(View.GONE);
			ckb_on_off.setVisibility(View.GONE);
		} else {
			btn_mem_set.setTextColor(Color.WHITE);
			btn_cru_set.setTextColor(Color.WHITE);
			btn_speed_limit.setTextColor(Color.BLUE);
			num_pk_mem6.setVisibility(View.VISIBLE);
			ckb_mem6.setVisibility(View.VISIBLE);
			tv_mem6.setVisibility(View.VISIBLE);
			ckb_mem1.setVisibility(View.GONE);
			ckb_mem2.setVisibility(View.GONE);
			ckb_mem3.setVisibility(View.GONE);
			ckb_mem4.setVisibility(View.GONE);
			ckb_mem5.setVisibility(View.GONE);
			ckb_mem6.setVisibility(View.GONE);
			ckb_on_off.setVisibility(View.GONE);
		}
	}

	public int findIndex(ArrayList<ISpeedItem> speedList, String title) {
		if (speedList == null) {
			return -1;
		}
		for (int index = 0; index < speedList.size(); index++) {
			if (speedList.get(index).getTitle().equals(title)) {
				return index;
			}
		}
		return -1;
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
			updateUI();
		}
	}
}
