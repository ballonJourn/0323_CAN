package com.hcn.autocan.SimpleSoft.VW;

import java.util.ArrayList;
import java.util.HashMap;

import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import com.hcn.autocan.View.ODBGridView;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class VWInfoFragment extends BaseFragment {

	private ODBGridView mGridview1 = null;
	private SimpleAdapter mAdapter1 = null;

	private ODBGridView mGridview2 = null;
	private SimpleAdapter mAdapter2 = null;
	private CanbusData_VW mCanbusData = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.vw_info_fragment;
	}
	
	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() == null) {
			return;
		}
		mCanbusData = (CanbusData_VW) mActivity.getCanService().getBaseDecorder().getCanbusData();
		mCanbusData.mCanShowDoorInfo = false;
		InitODBView();

	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		RefreshAll();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			mCanbusData.mCanShowDoorInfo = true;
		} else {
			mCanbusData.mCanShowDoorInfo = false;
			RefreshAll();
		}

	}

	void InitODBView() {
		int[] imagePicId = { R.drawable.odb_residualoil,
				R.drawable.odb_handbrake, R.drawable.odb_belts,
				R.drawable.odb_cleaningfluid, R.drawable.odb_batteryvoltage,
				R.drawable.odb_watertemp };
		int[] textNameId = { R.string.ODB_Residualoil, R.string.ODB_Handbrake,
				R.string.ODB_Belts, R.string.ODB_Cleaningfluid,
				R.string.ODB_Batteryvoltage, R.string.ODB_Watertemp

		};

		Object[] obj = { mCanbusData.mResidualOil, mCanbusData.mbBankbrake,
				mCanbusData.mbIsBelts, mCanbusData.mbIsCleanFluid,
				mCanbusData.mfBatteryV, mCanbusData.mWaterTemp };

		boolean[] sign = { mCanbusData.mbResidualOilNormal, mCanbusData.mbBankbrake==R.string.ODB_Notdown, mCanbusData.mbIsBelts==R.string.ODB_fasten,
				mCanbusData.mbCleanFluidNormal, mCanbusData.mbBatteryVNormal,
				true };

		ArrayList<HashMap<String, Object>> item = new ArrayList<HashMap<String, Object>>();

		for (int i = 0; i < 5; i++) {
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
		SimpleAdapter mAdapter1 = new SimpleAdapter(getActivity(), item,
				R.layout.vw_gridview_item1, new String[] { "imagePic", "textName",
						"textValue", "imageTitle" }, new int[] {
						R.id.odbimagePic, R.id.odbtextName, R.id.odbtextValue,
						R.id.odbimageTitle });

		mGridview1 = findViewById(R.id.OdbGridView01);
		mGridview1.setAdapter(mAdapter1);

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
		mAdapter2 = new SimpleAdapter(getActivity(), item2,
				R.layout.vw_gridview_item2, new String[] { "textValue", "textUnit",
						"textName" }, new int[] { R.id.textValue,
						R.id.textUnit, R.id.textName });

		mGridview2 = findViewById(R.id.OdbgridView2);
		mGridview2.setAdapter(mAdapter2);
	}

	public void updateDoorStatus() {
		if (mCanbusData==null) {
			return;
		}
		SetViewVisible(R.id.frontdoor, (mCanbusData.mFront == 1));
		SetViewVisible(R.id.reardoor, (mCanbusData.mRear == 1));
		SetViewVisible(R.id.leftfrontdoor, (mCanbusData.mFrontLeft == 1));
		SetViewVisible(R.id.rightfrontdoor, (mCanbusData.mFrontRight == 1));
		SetViewVisible(R.id.leftreardoor, (mCanbusData.mRearLeft == 1));
		SetViewVisible(R.id.rightreardoor, (mCanbusData.mRearRight == 1));
		TextView waringView = findViewById(R.id.warningtext);
		if (waringView == null) {
			return;
		}
		if (mCanbusData.mFrontLeft == 1 || mCanbusData.mFrontRight == 1
				|| mCanbusData.mRearLeft == 1 || mCanbusData.mRearRight == 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_notclose);
		} else if (mCanbusData.mFront == 1 && mCanbusData.mRear != 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_fornt);
		} else if (mCanbusData.mRear == 1 && mCanbusData.mFront != 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_rearBox);
		} else if (mCanbusData.mFront == 1 && mCanbusData.mRear == 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_forntandrear);
		} else {
			SetViewVisible(R.id.warningicon,false);
			waringView.setText(R.string.door_closeOk);
		}
	}

	private void updateGridViewItem(int index, int reid, boolean waring) {
		ODBGridView gridview = findViewById(R.id.OdbGridView01);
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
		ODBGridView gridview = findViewById(R.id.OdbGridView01);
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
		GridView gridview = findViewById(R.id.OdbgridView2);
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

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type == CanBaseData.ServiceConnected) {
			mCanbusData = (CanbusData_VW) mActivity.getCanService().getBaseDecorder().getCanbusData();
			InitODBView();
			RefreshAll();
		}
		if (canID == 0x09) {
			updateDoorStatus();
			updateGridViewItem(1, mCanbusData.mbBankbrake, mCanbusData.mbBankbrake==R.string.ODB_Notdown);
			updateGridViewItem(2, mCanbusData.mbIsBelts, mCanbusData.mbIsBelts==R.string.ODB_fasten);
		} else if (canID == 0x05) {
			updateGridViewItem2(1, mCanbusData.mCurSpeed);
		} else if (canID == 0x0A) {
			updateGridViewItem(4, mCanbusData.mfBatteryV,
					mCanbusData.mbBatteryVNormal);
			updateGridViewItem2(3, mCanbusData.mfOutsideT);
		} else if (canID == 0x0B) {
			updateGridViewItem(3, mCanbusData.mbIsCleanFluid,
					mCanbusData.mbCleanFluidNormal);
			updateGridViewItem(0, mCanbusData.mResidualOil,
					mCanbusData.mbResidualOilNormal);
			updateGridViewItem(4, mCanbusData.mfBatteryV,
					mCanbusData.mbBatteryVNormal);
		} else if (canID == 0x0C) {
			updateGridViewItem2(2, mCanbusData.mMile);
			updateGridViewItem(0, mCanbusData.mResidualOil,
					mCanbusData.mbResidualOilNormal);
		} else if (canID == 0x0D) {
			updateGridViewItem2(0, mCanbusData.mRotationRate);
		} else if (canID == 0x41) {//XP RZC
			RefreshAll();
		}else if (canID == 0x24) {//XP RZC
			updateDoorStatus();
		}
	}

	public void RefreshAll() {
        updateGridViewItem(0, mCanbusData.mResidualOil, mCanbusData.mbResidualOilNormal);
        updateGridViewItem(1, mCanbusData.mbBankbrake, mCanbusData.mbBankbrake==R.string.ODB_Notdown);
        updateGridViewItem(2, mCanbusData.mbIsBelts, mCanbusData.mbIsBelts==R.string.ODB_fasten);
        updateGridViewItem(3, mCanbusData.mbIsCleanFluid, mCanbusData.mbCleanFluidNormal);
        updateGridViewItem(4, mCanbusData.mfBatteryV, mCanbusData.mbBatteryVNormal);

        updateGridViewItem2(0, mCanbusData.mRotationRate);
        updateGridViewItem2(1, mCanbusData.mCurSpeed);
        updateGridViewItem2(2, mCanbusData.mMile);
        updateGridViewItem2(3, mCanbusData.mfOutsideT);
		updateDoorStatus();
	}

}
