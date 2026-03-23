package com.hcn.autocan.raise.VM;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import com.hcn.autocan.View.ODBGridView;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;

import android.os.Handler;
import android.os.Message;

import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.SimpleAdapter;
import android.widget.TextView;

public class ODBInfoFragment extends BaseFragment {

	private CanData_Raise_VM mCanbusData = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.canodbinfo2;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		RelativeLayout rootView = (RelativeLayout) findViewById(R.id.ODBpage);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		Update(canID);
	}

	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		if (mActivity.getCanService() != null) {
			mCanbusData = (CanData_Raise_VM) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		InitODBView();
		mCanbusData.mBoolOdbView = true;
	}

	public void onPause() {
		super.onPause();
		mCanbusData.mBoolOdbView = false;
	}

	void InitODBView() {
		int[] imagePicId = { R.drawable.odb_residualoil,
				R.drawable.odb_handbrake, R.drawable.odb_belts,
				R.drawable.odb_cleaningfluid, R.drawable.odb_batteryvoltage };
		int[] textNameId = { R.string.ODB_Residualoil, R.string.ODB_Handbrake,
				R.string.ODB_Belts, R.string.ODB_Cleaningfluid,
				R.string.ODB_Batteryvoltage

		};
		Object[] obj = { mCanbusData.mResidualOil, mCanbusData.mbBankbrake,
				mCanbusData.mbIsBelts, mCanbusData.mbIsCleanFluid,
				mCanbusData.mfBatteryV };

		boolean[] sign = { mCanbusData.mbResidualOilNormal, true, true,
				mCanbusData.mbCleanFluidNormal, mCanbusData.mbBatteryVNormal };

		ArrayList<HashMap<String, Object>> item = new ArrayList<HashMap<String, Object>>();
		int index = 5;
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_VW){
			//非普通大众（奥迪）清洗液状态换成副驾驶安全带
			imagePicId[3] = R.drawable.odb_belts;
			textNameId[2] = R.string.CheryDriverBelt;
			textNameId[3] = R.string.CheryPassengerBelt;
			mCanbusData.mbIsCleanFluid = R.string.ODB_Notfasten;
		}
		for (int i = 0; i < index; i++) {
			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("imagePic", imagePicId[i]);

			map.put("textName", getActivity().getString(textNameId[i]));
			if (i >= 1 && i <= 3) {
				map.put("textValue", getActivity().getString((Integer) obj[i]));
			} else {
				map.put("textValue", obj[i]);
			}

			if (sign[i]) {
				map.put("imageTitle", R.drawable.odb_sign_n);
			} else {
				map.put("imageTitle", R.drawable.odb_sign_p);
			}

			item.add(map);
		}
		SimpleAdapter adapter = new SimpleAdapter(getActivity(), item,
				R.layout.odboneview, new String[] { "imagePic", "textName",
						"textValue", "imageTitle" }, new int[] {
						R.id.odbimagePic, R.id.odbtextName, R.id.odbtextValue,
						R.id.odbimageTitle });

		ODBGridView gridview = (ODBGridView) findViewById(R.id.OdbGridView01);
		gridview.setAdapter(adapter);

		SetViewVisible(R.id.frontdoor, (mCanbusData.mFront == 1));
		SetViewVisible(R.id.reardoor, (mCanbusData.mRear == 1));
		SetViewVisible(R.id.leftfrontdoor, (mCanbusData.mFrontLeft == 1));
		SetViewVisible(R.id.rightfrontdoor, (mCanbusData.mFrontRight == 1));
		SetViewVisible(R.id.leftreardoor, (mCanbusData.mRearLeft == 1));
		SetViewVisible(R.id.rightreardoor, (mCanbusData.mRearRight == 1));

		TextView waringView = (TextView) findViewById(R.id.warningtext);
		if (waringView == null) {
			return;
		}
		if (mCanbusData.mFrontLeft == 1 || mCanbusData.mFrontRight == 1
				|| mCanbusData.mRearLeft == 1 || mCanbusData.mRearRight == 1) {

			waringView.setText(R.string.door_notclose);
		} else if (mCanbusData.mFront == 1 && mCanbusData.mRear != 1) {
			waringView.setText(R.string.door_fornt);
		} else if (mCanbusData.mRear == 1 && mCanbusData.mFront != 1) {
			waringView.setText(R.string.door_rearBox);
		} else if (mCanbusData.mFront == 1 && mCanbusData.mRear == 1) {
			waringView.setText(R.string.door_forntandrear);
		} else {
			waringView.setText(R.string.door_closeOk);
		}

		String[] strs = { mCanbusData.mRotationRate, mCanbusData.mCurSpeed,
				mCanbusData.mMile, mCanbusData.mfOutsideT };
		String[] strUnit = { "RPM", "KM/h", "km", "" };
		int[] reid2 = { R.string.ODB_Enginespeed, R.string.ODB_Velocity,
				R.string.ODB_Mileage, R.string.ODB_OutsideT };
		ArrayList<HashMap<String, Object>> item2 = new ArrayList<HashMap<String, Object>>();
		for (int i = 0; i < 4; i++) {
			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("textValue", strs[i]);
			map.put("textUnit", strUnit[i]);
			map.put("textName", getActivity().getString(reid2[i]));
			item2.add(map);
		}
		SimpleAdapter adapter2 = new SimpleAdapter(getActivity(), item2,
				R.layout.odbtwoview, new String[] { "textValue", "textUnit",
						"textName" }, new int[] { R.id.textValue,
						R.id.textUnit, R.id.textName });
		//西班牙语适配
		Locale currentLocale = getResources().getConfiguration().locale;
		String language = currentLocale.getLanguage();

		if (language.equals("es")) {
			SimpleAdapter.ViewBinder viewBinder = new SimpleAdapter.ViewBinder() {
				@Override
				public boolean setViewValue(View view, Object data, String textRepresentation) {
					if (view.getId() == R.id.textName) {
						// 修改视图内容，例如设置文本和字体大小
						if (view instanceof TextView) {
							((TextView) view).setText((String) data); // 设置文本内容
							((TextView) view).setTextSize(15); // 设置字体大小
						}
						return true; // 已处理
					}
					return false; // 未处理
				}
			};
			adapter2.setViewBinder(viewBinder);
		}
		ODBGridView gridview2 = (ODBGridView) findViewById(R.id.OdbgridView2);
		gridview2.setAdapter(adapter2);

		TextView carVersion = (TextView) findViewById(R.id.carversion);
		if (carVersion != null) {
			carVersion.setText(mCanbusData.getCanVersion());
		}

	}

	protected void Update(int mode) {
		// //InitODBView();
		if (mode == 1) {
			SetViewVisible(R.id.frontdoor, (mCanbusData.mFront == 1));
			SetViewVisible(R.id.reardoor, (mCanbusData.mRear == 1));
			SetViewVisible(R.id.leftfrontdoor, (mCanbusData.mFrontLeft == 1));
			SetViewVisible(R.id.rightfrontdoor, (mCanbusData.mFrontRight == 1));
			SetViewVisible(R.id.leftreardoor, (mCanbusData.mRearLeft == 1));
			SetViewVisible(R.id.rightreardoor, (mCanbusData.mRearRight == 1));
			ImageView warningicon = (ImageView)findViewById(R.id.warningicon);
			TextView waringView = (TextView) findViewById(R.id.warningtext);
			if (waringView == null) {
				return;
			}
			if (mCanbusData.mFrontLeft == 1 || mCanbusData.mFrontRight == 1
					|| mCanbusData.mRearLeft == 1
					|| mCanbusData.mRearRight == 1) {

				waringView.setText(R.string.door_notclose);
				warningicon.setVisibility(View.VISIBLE);
			} else if (mCanbusData.mFront == 1 && mCanbusData.mRear != 1) {
				waringView.setText(R.string.door_fornt);
				warningicon.setVisibility(View.VISIBLE);
			} else if (mCanbusData.mRear == 1 && mCanbusData.mFront != 1) {
				waringView.setText(R.string.door_rearBox);
				warningicon.setVisibility(View.VISIBLE);
			} else if (mCanbusData.mFront == 1 && mCanbusData.mRear == 1) {
				waringView.setText(R.string.door_forntandrear);
				warningicon.setVisibility(View.VISIBLE);
			} else {
				waringView.setText(R.string.door_closeOk);
				warningicon.setVisibility(View.INVISIBLE);
			}

			updateGridViewItem(1, mCanbusData.mbBankbrake,
					mCanbusData.mBreakFlag);
			updateGridViewItem(2, mCanbusData.mbIsBelts, mCanbusData.mBealtFlag);
			updateGridViewItem(3, mCanbusData.mbIsCleanFluid,
					mCanbusData.mbCleanFluidNormal);
		} else if (mode == 2) {
			updateGridViewItem(0, mCanbusData.mResidualOil,
					mCanbusData.mbResidualOilNormal);

			updateGridViewItem(4, mCanbusData.mfBatteryV,
					mCanbusData.mbBatteryVNormal);

			updateGridViewItem2(0, mCanbusData.mRotationRate);
			updateGridViewItem2(1, mCanbusData.mCurSpeed);
			updateGridViewItem2(2, mCanbusData.mMile);
			updateGridViewItem2(3, mCanbusData.mfOutsideT);

		} else if (mode == 3) {
			updateGridViewItem(0, mCanbusData.mResidualOil,
					mCanbusData.mbResidualOilNormal);

			updateGridViewItem(4, mCanbusData.mfBatteryV,
					mCanbusData.mbBatteryVNormal);

		}
	}

	private void updateGridViewItem(int index, int reid, boolean waring) {
		ODBGridView gridview = (ODBGridView) findViewById(R.id.OdbGridView01);
		if (gridview.getChildCount() <= 0) {
			return;
		}
		TextView textView = (TextView) (gridview.getChildAt(index)
				.findViewById(R.id.odbtextValue));
		SetViewText(textView, reid);

		ImageView waringView = (ImageView) (gridview.getChildAt(index)
				.findViewById(R.id.odbimageTitle));
		if (waringView != null) {
			if (waring) {
				waringView.setImageResource(R.drawable.odb_sign_n);
			} else {
				waringView.setImageResource(R.drawable.odb_sign_p);
			}
		}
	}

	private void updateGridViewItem(int index, String reStr, boolean waring) {
		ODBGridView gridview = (ODBGridView) findViewById(R.id.OdbGridView01);
		if (gridview.getChildCount() <= 0) {
			return;
		}
		TextView textView = (TextView) (gridview.getChildAt(index)
				.findViewById(R.id.odbtextValue));
		if (textView != null) {
			textView.setText(reStr);
		}
		ImageView waringView = (ImageView) (gridview.getChildAt(index)
				.findViewById(R.id.odbimageTitle));
		if (waringView != null) {
			if (waring) {
				waringView.setImageResource(R.drawable.odb_sign_n);
			} else {
				waringView.setImageResource(R.drawable.odb_sign_p);
			}
		}
	}

	private void updateGridViewItem2(int index, String reStr) {
		GridView gridview = (GridView) findViewById(R.id.OdbgridView2);
		if (gridview.getChildCount() <= 0) {
			return;
		}
		TextView textView = (TextView) (gridview.getChildAt(index)
				.findViewById(R.id.textValue));
		if (textView != null) {
			textView.setText(reStr);
		}
	}

	protected void SetViewText(TextView view, int nResID) {
		if (view != null) {
			view.setText(nResID);
		}
	}

	protected void SetViewImageByID(int id, int nResID) {
		ImageView view = (ImageView) findViewById(id);
		if (view != null) {
			view.setImageResource(nResID);
		}
	}

	protected void SetViewTextByID(int id, int nResID) {
		TextView view = (TextView) findViewById(id);
		if (view != null) {
			view.setText(nResID);
		}
	}

	protected void SetViewTextByID(int id, String textsource) {
		TextView view = (TextView) findViewById(id);
		if (view != null) {
			view.setText(textsource);
		}
	}

	protected void SetViewVisible(int id, boolean bVisible) {
		View view = (View) findViewById(id);
		if (view != null) {
			if (bVisible) {
				view.setVisibility(View.VISIBLE);
			} else {
				view.setVisibility(View.INVISIBLE);
			}
		}
	}

}
