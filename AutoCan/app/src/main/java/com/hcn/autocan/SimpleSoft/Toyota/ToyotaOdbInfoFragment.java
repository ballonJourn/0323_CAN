package com.hcn.autocan.SimpleSoft.Toyota;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class ToyotaOdbInfoFragment extends BaseFragment {

	private Resources mResources;
	private GridView gridView;
	String[] str = new String[13]; 
	private GridKmrOdbAdapter gKmrOdbAdapter;

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		RequestCarinfoData();
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mResources = this.getActivity().getResources();

		gridView = findViewById(R.id.kmrgridView);

		List<SettingItem> list1 = new ArrayList<SettingItem>();

		int[] value = { kmrodbinfoitem.E_car_belt,
				kmrodbinfoitem.E_car_key_state, kmrodbinfoitem.E_car_brake,
				kmrodbinfoitem.E_car_window, kmrodbinfoitem.E_car_oilpedal,
				kmrodbinfoitem.E_car_brakepedal, kmrodbinfoitem.E_car_loweream,
				kmrodbinfoitem.E_car_foglamp, kmrodbinfoitem.E_car_leftlamp,
				kmrodbinfoitem.E_car_leftfontlock,
				kmrodbinfoitem.E_car_leftrearlock,
				kmrodbinfoitem.E_carhighbeam,
				kmrodbinfoitem.E_car_rearfoglight,
				kmrodbinfoitem.E_car_rightturnlamp,
				kmrodbinfoitem.E_car_rightfontlock,
				kmrodbinfoitem.E_car_rightrearlock,
				kmrodbinfoitem.E_car_outdoortemp,
				kmrodbinfoitem.E_car_velocity, kmrodbinfoitem.E_car_mileage,
				kmrodbinfoitem.E_car_tripa, kmrodbinfoitem.E_car_battery,
				kmrodbinfoitem.E_car_enginespeed,
				kmrodbinfoitem.E_car_residualoil, kmrodbinfoitem.E_car_tripb,
				kmrodbinfoitem.E_car_width_lamp, kmrodbinfoitem.E_car_backcar_lamp,
				kmrodbinfoitem.E_car_brake_lamp, kmrodbinfoitem.E_car_warning_lamp,
				kmrodbinfoitem.E_car_available_trip,kmrodbinfoitem.E_car_avg_speed,};

		for (int i = 0; i < value.length; i++) {
			SettingItem aItem = new SettingItem(value[i], value[i]);
			list1.add(aItem);
		}
		gKmrOdbAdapter = new GridKmrOdbAdapter(list1);
		gridView.setAdapter(gKmrOdbAdapter);

		str[0] = mResources.getString(R.string.ODB_fasten);
		str[1] = mResources.getString(R.string.ODB_Notfasten);
		str[2] = mResources.getString(R.string.kmrODB_unkeynear);
		str[3] = mResources.getString(R.string.kmrODB_keynear);
		str[4] = mResources.getString(R.string.kmrODB_handebrake);
		str[5] = mResources.getString(R.string.kmrODB_unhandebrake);
		str[6] = mResources.getString(R.string.kmrODB_windowdown);
		str[7] = mResources.getString(R.string.ODB_Open);
		str[8] = mResources.getString(R.string.kmrODB_close);
		str[9] = mResources.getString(R.string.kmrODB_brakepedal);
		str[10] = mResources.getString(R.string.kmrODB_unbrakepedal);
		str[11] = mResources.getString(R.string.kmrODB_lock);
		str[12] = mResources.getString(R.string.kmrODB_unlock);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			RequestCarinfoData();
			if (gKmrOdbAdapter != null) {
				gKmrOdbAdapter.notifyDataSetChanged();
			}
		}
	}

	public void RequestCarinfoData(){
		{
			byte[] data={(byte) 0x90,0x02,0x41,0x01};
			if (mActivity.getCanService()!=null) {
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
				data[3]=0x02;
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
				data[3]=0x03;
				mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
			}
		}
	}
	
	protected void SetViewTextByID(int id, int nResID) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(nResID);
		}
	}

	protected void SetViewTextByID(int id, String textsource) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(textsource);
		}
	}

	protected void SetViewVisible(int id, boolean bVisible) {
		View view = findViewById(id);
		if (view != null) {
			if (bVisible) {
				view.setVisibility(View.VISIBLE);
			} else {
				view.setVisibility(View.INVISIBLE);
			}
		}
	}

	public class GridKmrOdbAdapter extends BaseAdapter {

		private static final String TAG = "GridKmrOdbAdapter";
		private LayoutInflater mInflater;
		private List<SettingItem> mItems;

		public GridKmrOdbAdapter(List<SettingItem> list) {
			mInflater = (LayoutInflater) CanApp
					.GetInstance()
					.getApplicationContext()
					.getSystemService(
							CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
			mItems = list;
		}

		@Override
		public int getCount() {

			// // TODO Auto-generated method stub
			return mItems.size();
		}

		@Override
		public Object getItem(int position) {
			// // TODO Auto-generated method stub
			return mItems.get(position);
		}

		@Override
		public long getItemId(int position) {
			// // TODO Auto-generated method stub
			return position;
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			// // TODO Auto-generated method stub
			SettingHoldOdbEx settingHold = null;
			if (convertView == null) {
				convertView = mInflater.inflate(R.layout.kmrgridview_item,
						parent, false);
				TextView info = (TextView) convertView
						.findViewById(R.id.obditemText);
				TextView info2 = (TextView) convertView
						.findViewById(R.id.obditemTextinfo);
				ImageView state = (ImageView) convertView
						.findViewById(R.id.obditemImage);

				settingHold = new SettingHoldOdbEx(info, info2, state);
				convertView.setTag(settingHold);
			} else {
				settingHold = (SettingHoldOdbEx) convertView.getTag();
			}
			SettingItem settingItem = mItems.get(position);

			if (mActivity.getCanService()!=null) {
				CanbusData_Toyota canbusData = (CanbusData_Toyota) mActivity.getCanService().getBaseDecorder().getCanbusData();
				RefreshUI(canbusData, settingHold, settingItem, position);
			}

			return convertView;
		}

		public void RefreshUI(CanbusData_Toyota cToyota,
				SettingHoldOdbEx settingHold, SettingItem settingItem, int pos) {
			String string;
			string = String.format("%dkm/h", cToyota.dwMomentSpeed);
			switch (settingItem.index) {
			case kmrodbinfoitem.E_car_belt:
				settingHold.imageView.setImageResource(R.drawable.car_belt);
				settingHold.textView.setText(R.string.car_belt);
				if (cToyota.bSafetyBeltState == 1) {
					settingHold.textView2.setText(str[0]);
					settingHold.textView2.setTextColor(Color.WHITE);
				} else {
					settingHold.textView2.setText(str[1]);
					settingHold.textView2.setTextColor(Color.RED);
				}
				break;
			case kmrodbinfoitem.E_car_key_state:
				settingHold.imageView
						.setImageResource(R.drawable.car_key_state);
				settingHold.textView.setText(R.string.car_keystate);
				if (cToyota.bKeyLeftState == 1) {
					settingHold.textView2.setText(str[2]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[3]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_brake:
				settingHold.imageView.setImageResource(R.drawable.car_brake);
				settingHold.textView.setText(R.string.car_handlebrake);
				if (cToyota.bHandBrake == 1) {
					settingHold.textView2.setText(str[4]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[5]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_window:
				settingHold.imageView.setImageResource(R.drawable.car_window);
				settingHold.textView.setText(R.string.car_filter);
				if (cToyota.bDriveCarWindow == 1) {
					settingHold.textView2.setText(str[6]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_oilpedal:
				settingHold.imageView.setImageResource(R.drawable.car_oilpedal);
				settingHold.textView.setText(R.string.car_pedal);
				if (cToyota.bOilPedal == 1) {
					settingHold.textView2.setText(str[9]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[10]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_brakepedal:
				settingHold.imageView
						.setImageResource(R.drawable.car_brakepedal);
				settingHold.textView.setText(R.string.car_brakepedal);
				if (cToyota.bBrakePedal == 1) {
					settingHold.textView2.setText(str[9]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[10]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_loweream:
				settingHold.imageView.setImageResource(R.drawable.car_loweream);
				settingHold.textView.setText(R.string.car_loweream);
				if (cToyota.bDippedHeadlight == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_foglamp:
				settingHold.imageView.setImageResource(R.drawable.car_foglamp);
				settingHold.textView.setText(R.string.car_foglamp);
				if (cToyota.bFrontfoglamp == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_leftlamp:
				settingHold.imageView.setImageResource(R.drawable.car_leftlamp);
				settingHold.textView.setText(R.string.leftturnlamp);
				if (cToyota.bLeftSteeringlamp == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_leftfontlock:
				settingHold.imageView
						.setImageResource(R.drawable.car_leftfontlock);
				settingHold.textView.setText(R.string.leftfrontlock);
				if (cToyota.bLeftFrontLock == 1) {
					settingHold.textView2.setText(str[12]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[11]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_leftrearlock:
				settingHold.imageView
						.setImageResource(R.drawable.car_leftrearlock);
				settingHold.textView.setText(R.string.leftrearlock);
				if (cToyota.bLeftBackLock == 1) {
					settingHold.textView2.setText(str[12]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[11]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_carhighbeam:
				settingHold.imageView.setImageResource(R.drawable.carhighbeam);
				settingHold.textView.setText(R.string.highbeam);
				if (cToyota.bHighBeam == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_rearfoglight:
				settingHold.imageView
						.setImageResource(R.drawable.car_rearfoglight);
				settingHold.textView.setText(R.string.foglight);
				if (cToyota.bRearfoglamp == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_rightturnlamp:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightturnlamp);
				settingHold.textView.setText(R.string.rightturnlamp);
				if (cToyota.bRightSteeringlamp == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_rightfontlock:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightfontlock);
				settingHold.textView.setText(R.string.rightfrontlock);
				if (cToyota.bRightFrontLock == 1) {
					settingHold.textView2.setText(str[12]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[11]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_rightrearlock:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightrearlock);
				settingHold.textView.setText(R.string.rightrearlock);
				if (cToyota.bRightBackLock == 1) {
					settingHold.textView2.setText(str[12]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[11]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_outdoortemp:
				settingHold.imageView
						.setImageResource(R.drawable.car_outdoortemp);
				settingHold.textView.setText(R.string.outdoortemp);
				string = String.format("%d", cToyota.bOutdoorTemp);
				String uString = getActivity().getResources().getString(
						R.string.kmrtempunit);
				string += uString;
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_velocity:
				settingHold.imageView.setImageResource(R.drawable.car_velocity);
				settingHold.textView.setText(R.string.velocity);
				string = String.format("%dkm/h", cToyota.dwMomentSpeed);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_mileage:
				settingHold.imageView.setImageResource(R.drawable.car_mileage);
				settingHold.textView.setText(R.string.mileage);
				string = String.format("%dkm", cToyota.dwTotalMileage);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_tripa:
				settingHold.imageView.setImageResource(R.drawable.car_mileage);
				settingHold.textView.setText("TRIPA");
				string = String.format(Locale.ENGLISH,"%.1f km", (cToyota.dwTrip_A) / 10);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_battery:
				settingHold.imageView.setImageResource(R.drawable.car_battery);
				settingHold.textView.setText(R.string.battery);
				string = String.format(Locale.ENGLISH,"%.1fV", (cToyota.bBatteryVoltage) / 10);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_enginespeed:
				settingHold.imageView
						.setImageResource(R.drawable.car_enginespeed);
				settingHold.textView.setText(R.string.enginespeed);
				string = String.format("%dr/min", cToyota.dwEngineSpeed);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_residualoil:
				settingHold.imageView
						.setImageResource(R.drawable.car_residualoil);
				settingHold.textView.setText(R.string.residualoil);
				string = String.format(Locale.ENGLISH,"%.1fL", (cToyota.dwSurplusOil) / 10);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_tripb:
				settingHold.imageView.setImageResource(R.drawable.car_mileage);
				settingHold.textView.setText("TRIPB");
				string = String.format(Locale.ENGLISH,"%.1f km", (cToyota.dwTrip_B) / 10);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_width_lamp:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightturnlamp);
				settingHold.textView.setText(R.string.raise_lightbub7);
				if (cToyota.bWidthLamp == 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_backcar_lamp:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightturnlamp);
				settingHold.textView.setText(R.string.backcar_light);
				if (cToyota.bBackcarLamp== 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_brake_lamp:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightturnlamp);
				settingHold.textView.setText(R.string.brake_light);
				if (cToyota.bBrakeLamp== 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_warning_lamp:
				settingHold.imageView
						.setImageResource(R.drawable.car_rightturnlamp);
				settingHold.textView.setText(R.string.warning_light);
				if (cToyota.bWarningLamp== 1) {
					settingHold.textView2.setText(str[7]);
					settingHold.textView2.setTextColor(Color.RED);
				} else {
					settingHold.textView2.setText(str[8]);
					settingHold.textView2.setTextColor(Color.WHITE);
				}
				break;
			case kmrodbinfoitem.E_car_available_trip:
				settingHold.imageView.setImageResource(R.drawable.car_mileage);
				settingHold.textView.setText(R.string.lefttrip);
				settingHold.textView2.setText(cToyota.bAvailableTrip+"km");
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			case kmrodbinfoitem.E_car_avg_speed:
				settingHold.imageView.setImageResource(R.drawable.car_velocity);
				settingHold.textView.setText(R.string.avgspeed);
				string = String.format("%.1f km/h", cToyota.bAvgSpeed);
				settingHold.textView2.setText(string);
				settingHold.textView2.setTextColor(Color.WHITE);
				break;
			default:
				break;
			}
		}

	}

	public static class SettingHoldOdbEx {
		public TextView textView;
		public TextView textView2;
		public ImageView imageView;

		SettingHoldOdbEx(TextView txt, TextView tView, ImageView iView) {
			textView = txt;
			imageView = iView;
			textView2 = tView;
		}
	}

	public static class kmrodbinfoitem {
		public final static byte E_car_belt = 1; // //��ȫ��
		public final static byte E_car_key_state = 2; // // Կ��״̬
		public final static byte E_car_brake = 3; // // ��ɲ״̬
		public final static byte E_car_window = 4; // // ������
		public final static byte E_car_oilpedal = 5; // // ����̤��
		public final static byte E_car_brakepedal = 6; // // �ƶ�̤��
		public final static byte E_car_loweream = 7; // // ����
		public final static byte E_car_foglamp = 8; // // ǰ���
		public final static byte E_car_leftlamp = 9; // // ��ת���
		public final static byte E_car_leftfontlock = 10; // // ��ǰ����
		public final static byte E_car_leftrearlock = 11; // // �������
		public final static byte E_carhighbeam = 12; // //
		public final static byte E_car_rearfoglight = 13; // //
		public final static byte E_car_rightturnlamp = 14; // //
		public final static byte E_car_rightfontlock = 15; // //
		public final static byte E_car_rightrearlock = 16; // //
		public final static byte E_car_outdoortemp = 17;
		public final static byte E_car_velocity = 18; // //
		public final static byte E_car_mileage = 19;
		public final static byte E_car_tripa = 20;
		public final static byte E_car_battery = 21;
		public final static byte E_car_enginespeed = 22; // //
		public final static byte E_car_residualoil = 23; // //
		public final static byte E_car_tripb = 24; // //
		public final static byte E_car_width_lamp = 25;
		public final static byte E_car_backcar_lamp =26;
		public final static byte E_car_brake_lamp =27;
		public final static byte E_car_warning_lamp =28;
		public final static byte E_car_available_trip =29;
		public final static byte E_car_avg_speed = 30;
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrodbinfoex;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.OdbInfoType == type
				||canID==0x41//XP
				||canID==0xFD) {//XBS
			if (gKmrOdbAdapter != null) {
				gKmrOdbAdapter.notifyDataSetChanged();
			}
		}

	}

}
