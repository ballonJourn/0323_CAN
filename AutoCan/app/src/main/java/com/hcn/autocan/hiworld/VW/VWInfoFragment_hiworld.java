package com.hcn.autocan.hiworld.VW;

import java.util.ArrayList;
import java.util.HashMap;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import com.hcn.autocan.R;
import com.hcn.autocan.View.ODBGridView;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.LogUtil;

public class VWInfoFragment_hiworld extends BaseFragment {

	private ODBGridView mGridview1 = null;
	private SimpleAdapter mAdapter1 = null;

	private ODBGridView mGridview2 = null;
	
	private SimpleAdapter mAdapter2 = null;
	private CanBaseData mCanbusData = null;
	ArrayList<HashMap<String, Object>> item = new ArrayList<HashMap<String, Object>>();
	ArrayList<HashMap<String, Object>> item2 = new ArrayList<HashMap<String, Object>>();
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
		mCanbusData = mActivity.getCanService().getBaseDecorder().getCanbusData();
		mCanbusData.mObdsomeInfo.mCanShowDoorInfo = false;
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
		LogUtil.i("whj", "onHiddenChanged:"+hidden);
		if (hidden) {
			mCanbusData.mObdsomeInfo.mCanShowDoorInfo = true;
		} else {
			mCanbusData.mObdsomeInfo.mCanShowDoorInfo = false;
			RefreshAll();
		}

	}

	void InitODBView() {
		if (item.size() > 0) {
			item.clear();
		}
		for (int i = 0; i < mCanbusData.mObdsomeInfo.mItemOBDDatas.size(); i++) {
			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("imagePic", mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mImagePicRId);

			map.put("textName", getActivity().getString(mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mNameRid));
			
			if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue instanceof Integer) {
				map.put("textValue", getActivity().getString((Integer) mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue));
			} else if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue instanceof String) {
				map.put("textValue", mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue);
			}

			if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mSignal) {
				map.put("imageTitle", R.drawable.odb_sign_n);
			} else {
				map.put("imageTitle", R.drawable.odb_sign_p);
			}

			item.add(map);
		}
		Log.i("whj", "item.size = " + item.size());
		mAdapter1 = new SimpleAdapter(getActivity(), item,
				R.layout.vw_gridview_item1, new String[] { "imagePic", "textName",
						"textValue", "imageTitle" }, new int[] {
						R.id.odbimagePic, R.id.odbtextName, R.id.odbtextValue,
						R.id.odbimageTitle });

		mGridview1 = findViewById(R.id.OdbGridView01);
		mGridview1.setAdapter(mAdapter1);
		
		if (item2.size() > 0) {
			item2.clear();
		}
		
		
		for (int i = 0; i < mCanbusData.mObdsomeInfo.mItemOBDDatas_2.size(); i++) {
			HashMap<String, Object> map = new HashMap<String, Object>();
			map.put("textValue", mCanbusData.mObdsomeInfo.mItemOBDDatas_2.get(i).mValue);
			map.put("textUnit", mCanbusData.mObdsomeInfo.mItemOBDDatas_2.get(i).mUnitString);
			map.put("textName", getActivity().getString(mCanbusData.mObdsomeInfo.mItemOBDDatas_2.get(i).mNameRid));
			item2.add(map);
		}
		mAdapter2 = new SimpleAdapter(getActivity(), item2,
				R.layout.vw_gridview_item2, new String[] { "textValue", "textUnit",
						"textName" }, new int[] { R.id.textValue,
						R.id.textUnit, R.id.textName });
		Log.i("whj", "item2.size = " + item2.size());
		mGridview2 = findViewById(R.id.OdbgridView2);
		mGridview2.setAdapter(mAdapter2);
	}

	private void updateOBDInfo(){
		LogUtil.i("whj", "updateOBDInfo");
		
		if (mCanbusData.mObdsomeInfo.mItemOBDDatas_2.size() != item2.size()
				|| mCanbusData.mObdsomeInfo.mItemOBDDatas.size() != item.size()) {
			InitODBView();
		}
		else {
			LogUtil.i("whj", "updateOBDInfo item.size():"+item.size());
			for (int i = 0; i < item.size(); i++) {
				if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue instanceof Integer) {
					item.get(i).put("textValue", getActivity().getString((Integer) mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue));
				} else if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue instanceof String) {
					item.get(i).put("textValue", mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mValue);
				}

				if (mCanbusData.mObdsomeInfo.mItemOBDDatas.get(i).mSignal) {
					item.get(i).put("imageTitle", R.drawable.odb_sign_n);
				} else {
					item.get(i).put("imageTitle", R.drawable.odb_sign_p);
				}
			}
			LogUtil.i("whj", "updateOBDInfo item2.size():"+item2.size());
			for (int i = 0; i < item2.size(); i++) {
				item2.get(i).put("textValue", mCanbusData.mObdsomeInfo.mItemOBDDatas_2.get(i).mValue);
			}
			if (mAdapter1 != null) {
				mAdapter1.notifyDataSetChanged();
			}
			if (mAdapter2 != null) {
				mAdapter2.notifyDataSetChanged();
			}
			
		}
		
		
	}
	public void updateDoorStatus() {
		if (mCanbusData==null) {
			return;
		}
		SetViewVisible(R.id.frontdoor, (mCanbusData.mObdsomeInfo.mFront == 1));
		SetViewVisible(R.id.reardoor, (mCanbusData.mObdsomeInfo.mRear == 1));
		SetViewVisible(R.id.leftfrontdoor, (mCanbusData.mObdsomeInfo.mFrontLeft == 1));
		SetViewVisible(R.id.rightfrontdoor, (mCanbusData.mObdsomeInfo.mFrontRight == 1));
		SetViewVisible(R.id.leftreardoor, (mCanbusData.mObdsomeInfo.mRearLeft == 1));
		SetViewVisible(R.id.rightreardoor, (mCanbusData.mObdsomeInfo.mRearRight == 1));
		TextView waringView = findViewById(R.id.warningtext);
		if (waringView == null) {
			return;
		}
		if (mCanbusData.mObdsomeInfo.mFrontLeft == 1 || mCanbusData.mObdsomeInfo.mFrontRight == 1
				|| mCanbusData.mObdsomeInfo.mRearLeft == 1 || mCanbusData.mObdsomeInfo.mRearRight == 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_notclose);
		} else if (mCanbusData.mObdsomeInfo.mFront == 1 && mCanbusData.mObdsomeInfo.mRear != 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_fornt);
		} else if (mCanbusData.mObdsomeInfo.mRear == 1 && mCanbusData.mObdsomeInfo.mFront != 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_rearBox);
		} else if (mCanbusData.mObdsomeInfo.mFront == 1 && mCanbusData.mObdsomeInfo.mRear == 1) {
			SetViewVisible(R.id.warningicon,true);
			waringView.setText(R.string.door_forntandrear);
		} else {
			SetViewVisible(R.id.warningicon,false);
			waringView.setText(R.string.door_closeOk);
		}
	}

	public void updateCanVersion() {
		if (mCanbusData.mObdsomeInfo==null) {
			return;
		}
		TextView carVersion = findViewById(R.id.carversion);
		if (carVersion != null) {
			carVersion.setText(mCanbusData.getCanVersion());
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

	protected void SetViewImageByID(int id, int nResID) {
		ImageView view = findViewById(id);
		if (view != null) {
			view.setImageResource(nResID);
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

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type == CanBaseData.CanVersionType) {
			updateCanVersion();
		}else if (type == CanBaseData.ServiceConnected) {
			mCanbusData =  mActivity.getCanService().getBaseDecorder().getCanbusData();
			InitODBView();
			RefreshAll();
		}
		else if (type == CanBaseData.CanCarInfo) {
			updateOBDInfo();
			updateDoorStatus();
		}
		
	}

	public void RefreshAll() {
		updateOBDInfo();
		updateDoorStatus();
		updateCanVersion();
	}

}
