package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleAdapter;
import android.widget.TabHost;
import android.widget.TextView;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

public class VWGolfInfoFragment extends BaseFragment {
	CanbusData_VWGolfMQB mCanbusData=null;
	private ListView listSelfstarting = null;
	private ListView listSelfrefueling = null;
	private ListView listLongrive = null;
	private ListView listViewWarnInfo = null;
	private ListView listViewReport = null;
	private ListView listconsumers = null;
	SimpleAdapter adapterSelfstarting = null;
	SimpleAdapter adapterSelfrefueling = null;
	SimpleAdapter adapterLongrive = null;
	ArrayAdapter<String> adapterconsumers = null;
	ArrayAdapter<String> adapterWarnInfo = null;
	ArrayAdapter<String> adapterReportInfo = null;

	// private TextView textViewReportInfoTextView = null;
	private TextView textViewUnitTextView = null;
	private ProgressBar progressBarShushiBar = null;

	List<String> listWarnInfoData = new ArrayList<String>();
	List<String> listReportInfoData = new ArrayList<String>();
	List<String> listconsumersData = new ArrayList<String>();
	List<Map<String, Object>> listSelfstartingData = new ArrayList<Map<String, Object>>();
	List<Map<String, Object>> listSelfrefuelingData = new ArrayList<Map<String, Object>>();
	List<Map<String, Object>> listLongriveData = new ArrayList<Map<String, Object>>();
	TextView Selfrefueling = null;
	TextView textView2 = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.golftap;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData=(CanbusData_VWGolfMQB) mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		RefreshAll();
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		TabHost tabHost = findViewById(R.id.myTabHost);
		tabHost.setup();
		tabHost.addTab(tabHost.newTabSpec("tab1")
				.setIndicator(getString(R.string.DrivingataStr))
				.setContent(R.id.DrvingInfo));
		tabHost.addTab(tabHost.newTabSpec("tab2")
				.setIndicator(getString(R.string.CovenienceConsum))
				.setContent(R.id.dianqi));
		tabHost.addTab(tabHost.newTabSpec("tab3")
				.setIndicator(getString(R.string.StartStopinfo))
				.setContent(R.id.wranInfo));
		tabHost.addTab(tabHost.newTabSpec("tab4")
				.setIndicator(getString(R.string.ReportInfo))
				.setContent(R.id.ReportInfo));
		for (int i = 0; i < tabHost.getTabWidget().getChildCount(); i++) {
			TextView tabs_title = (TextView)tabHost.getTabWidget().getChildAt(i).findViewById(android.R.id.title);
			tabs_title.setTextSize(20);
			tabs_title.setGravity(Gravity.CENTER);
			tabs_title.getLayoutParams().height = MATCH_PARENT;
			tabs_title.getLayoutParams().width = MATCH_PARENT;
		}
		listSelfstarting = findViewById(R.id.listSelfstarting);
		listSelfrefueling = findViewById(R.id.listSelfrefueling);
		listLongrive = findViewById(R.id.listLongrive);
		Selfrefueling = findViewById(R.id.Selfrefueling);
		textView2 = findViewById(R.id.textView2);
		//西班牙语适配
		Locale currentLocale = getResources().getConfiguration().locale;
		String language = currentLocale.getLanguage();
		if (language.equals("es")) {
			Selfrefueling.setTextSize(25);
			textView2.setTextSize(30);
		}
		adapterSelfstarting = new SimpleAdapter(getActivity(),
				getDataSelfstarting(), R.layout.golfstateadapter, new String[] {
						"name", "value" }, new int[] { R.id.textViewName,
						R.id.textViewValue });
		listSelfstarting.setAdapter(adapterSelfstarting);
		adapterSelfrefueling = new SimpleAdapter(getActivity(),
				getDataSelfrefueling(), R.layout.golfstateadapter,
				new String[] { "name", "value" }, new int[] {
						R.id.textViewName, R.id.textViewValue });
		listSelfrefueling.setAdapter(adapterSelfrefueling);
		adapterLongrive = new SimpleAdapter(getActivity(), getDataLongrive(),
				R.layout.golfstateadapter, new String[] { "name", "value" },
				new int[] { R.id.textViewName, R.id.textViewValue });
		listLongrive.setAdapter(adapterLongrive);

		listViewWarnInfo = findViewById(R.id.listwarninfo);
		adapterWarnInfo = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getWarnIfoData());
		listViewWarnInfo.setAdapter(adapterWarnInfo);

		listViewReport = findViewById(R.id.listReport);
		adapterReportInfo = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getReportIfoData());
		listViewReport.setAdapter(adapterReportInfo);

		progressBarShushiBar = findViewById(R.id.progressBarshushi);
		if (progressBarShushiBar != null) {
			progressBarShushiBar.setMax(100);
			progressBarShushiBar.setProgress(0);
		}

		textViewUnitTextView = findViewById(R.id.textviewUnit);

		listconsumers = findViewById(R.id.listconsumers);
		adapterconsumers = new ArrayAdapter<String>(getActivity(),
				android.R.layout.simple_expandable_list_item_1,
				getConsumersData());
		listconsumers.setAdapter(adapterconsumers);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (!hidden) {
			RefreshAll();
		}
	}

	private List<String> getConsumersData() {
		return listconsumersData;
	}

	private List<String> getWarnIfoData() {

		return listWarnInfoData;
	}

	private List<String> getReportIfoData() {
		return listReportInfoData;
	}

	private void setConsumersTextViewText() {
		
		if (mCanbusData.m_ConvConsumerUnit == 0) {
			textViewUnitTextView.setText(String.valueOf(mCanbusData.m_ConvConsumer)
					+ "gal/h");
			progressBarShushiBar.setMax(250);
			progressBarShushiBar.setProgress(mCanbusData.m_ConvConsumer);
		} else if (mCanbusData.m_ConvConsumerUnit == 1) {
			textViewUnitTextView.setText(String.valueOf(mCanbusData.m_ConvConsumer)
					+ "l/h");
			progressBarShushiBar.setMax(1000);
			progressBarShushiBar.setProgress(mCanbusData.m_ConvConsumer);
		}

	}

	void RefreshReportInfoData() {
		if (listReportInfoData != null) {
			listReportInfoData.clear();
		}

		if (mCanbusData.m_TotalReports == 1) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
		} else if (mCanbusData.m_TotalReports == 2) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
		} else if (mCanbusData.m_TotalReports == 3) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
		} else if (mCanbusData.m_TotalReports == 4) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
		} else if (mCanbusData.m_TotalReports == 5) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
			listReportInfoData.add(findReportString(mCanbusData.m_Report5));

		} else if (mCanbusData.m_TotalReports == 6) {
			listReportInfoData.add(findReportString(mCanbusData.m_Report1));
			listReportInfoData.add(findReportString(mCanbusData.m_Report2));
			listReportInfoData.add(findReportString(mCanbusData.m_Report3));
			listReportInfoData.add(findReportString(mCanbusData.m_Report4));
			listReportInfoData.add(findReportString(mCanbusData.m_Report5));
			listReportInfoData.add(findReportString(mCanbusData.m_Report6));
		}
		adapterReportInfo.notifyDataSetInvalidated();

	}

	void RefreshStarStopInfoData() {
		if (listWarnInfoData != null) {
			listWarnInfoData.clear();
		}

		if (mCanbusData.m_TotalTips == 0) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Start_Stop)));
		} else if (mCanbusData.m_TotalTips == 1) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
		} else if (mCanbusData.m_TotalTips == 2) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
		} else if (mCanbusData.m_TotalTips == 3) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
		} else if (mCanbusData.m_TotalTips == 4) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
		} else if (mCanbusData.m_TotalTips == 5) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip5)));

		} else if (mCanbusData.m_TotalTips == 6) {
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip1)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip2)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip3)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip4)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip5)));
			listWarnInfoData.add(getString(findStartstopId(mCanbusData.m_Tip6)));
		}
		adapterWarnInfo.notifyDataSetInvalidated();

	}

	void RefreshConsumersInfoData() {
		if (listconsumersData != null) {
			listconsumersData.clear();
		}

		if (mCanbusData.m_TotalInfo == 1) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
		} else if (mCanbusData.m_TotalInfo == 2) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
		} else if (mCanbusData.m_TotalInfo == 3) {
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo1)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo2)));
			listconsumersData.add(getString(findConsumersId(mCanbusData.m_ConvInfo3)));
		}
		adapterconsumers.notifyDataSetInvalidated();
	}

	int findConsumersId(int index) {
		return (R.string.GolfAirCondition + index - 1);
	}

	int findStartstopId(int index) {
		int id = 0;
		if (index >= 0x30 && index <= 0x38) {// by bli
			id = R.string.GolfstartStop00 + index;
		} else {
			id = R.string.GolfstartStop00 + index;
		}
		return id;
	}

	String findReportString(int index) {
		int Rid = 0;
		if (index == 0) {
			Rid = R.string.GolfReport00;
		} else if (index == 1) {
			Rid = R.string.GolfReport01;
		} else if (index == 0x22) {
			Rid = R.string.GolfReport34;
		} else if (index == 0x94) {
			Rid = R.string.GolfReport148;
		} else if (index == 0x9a) {
			Rid = R.string.GolfReport154;
		}
		if (Rid == 0) {
			return " ";
		}
		return getString(Rid);
	}

	private List<Map<String, Object>> getDataSelfstarting() {

		Map<String, Object> map = new HashMap<String, Object>();// //

		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listSelfstartingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");
		listSelfstartingData.add(map);
		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.RangeXuHang));
		map.put("value", "--");
		listSelfstartingData.add(map);
		return listSelfstartingData;
	}

	private List<Map<String, Object>> getDataSelfrefueling() {

		Map<String, Object> map = new HashMap<String, Object>(); // //

		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");
		listSelfrefuelingData.add(map);

		return listSelfrefuelingData;
	}

	private List<Map<String, Object>> getDataLongrive() {

		Map<String, Object> map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.AverSpeed));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.Distance));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// //
		map.put("name", getString(R.string.TravelTime));
		map.put("value", "--");
		listLongriveData.add(map);

		map = new HashMap<String, Object>();// ////
		map.put("name", getString(R.string.AverConsum));
		map.put("value", "--");

		listLongriveData.add(map);

		return listLongriveData;
	}

	void RefreshDrivingData() {

		if (mCanbusData.m_AvgSpeedStartUnit == 0) {
			listSelfstartingData.get(0).put("value",
					mCanbusData.m_AvgSpeedStart / 10 + "Km/h");
		} else {
			listSelfstartingData.get(0).put("value",
					mCanbusData.m_AvgSpeedStart / 10 + "mph");
		}

		if (mCanbusData.m_AvgSpeedRefulUnit == 0) {
			listSelfrefuelingData.get(0).put("value",
					mCanbusData.m_AvgSpeedReful / 10 + "Km/h");
		} else {
			listSelfrefuelingData.get(0).put("value",
					mCanbusData.m_AvgSpeedReful / 10 + "mph");
		}

		if (mCanbusData.m_AvgSpeedLongUnit == 0) {
			listLongriveData.get(0).put("value",
					mCanbusData.m_AvgSpeedLong / 10 + "Km/h");
		} else {
			listLongriveData.get(0).put("value",
					mCanbusData.m_AvgSpeedLong / 10 + "mph");
		}

		if (mCanbusData.m_DistanceStartUint == 0) {
			listSelfstartingData.get(1).put("value",
					mCanbusData.m_DistanceStart / 10 + "Km");
		} else {
			listSelfstartingData.get(1).put("value",
					mCanbusData.m_DistanceStart / 10 + "mile");
		}

		if (mCanbusData.m_DistanceRefuelUnit == 0) {
			listSelfrefuelingData.get(1).put("value",
					mCanbusData.m_DistanceRefuel / 10 + "Km");
		} else {
			listSelfrefuelingData.get(1).put("value",
					mCanbusData.m_DistanceRefuel / 10 + "mile");
		}

		if (mCanbusData.m_DistanceLongTermUnit == 0) {
			listLongriveData.get(1).put("value",
					mCanbusData.m_DistanceLongTerm / 10 + "Km");
		} else {
			listLongriveData.get(1).put("value",
					mCanbusData.m_DistanceLongTerm / 10 + "mile");
		}

		listSelfstartingData.get(2)
				.put("value", mCanbusData.m_TravelTimeStart + "min");
		listSelfrefuelingData.get(2).put("value",
				mCanbusData.m_TravelTimeReful + "min");
		listLongriveData.get(2).put("value", mCanbusData.m_TravelTimeLong + "min");

		if (mCanbusData.m_AvgConsumStartUnit == 0) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumStartUnit == 1) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "Km/L");
		} else if (mCanbusData.m_AvgConsumStartUnit == 2) {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "mpg(UK)");
		} else {
			listSelfstartingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumStart) + "mpg(US)");
		}

		if (mCanbusData.m_AvgConsumRefulUnit == 0) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumRefulUnit == 1) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "Km/L");
		} else if (mCanbusData.m_AvgConsumRefulUnit == 2) {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "mpg(UK)");
		} else {
			listSelfrefuelingData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumReful) + "mpg(US)");
		}

		if (mCanbusData.m_AvgConsumLongUnit == 0) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "L/100Km");
		} else if (mCanbusData.m_AvgConsumLongUnit == 1) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "Km/L");
		} else if (mCanbusData.m_AvgConsumLongUnit == 2) {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "mpg(UK)");
		} else {
			listLongriveData.get(3).put("value",
					Avgdata(mCanbusData.m_AvgConsumLong) + "mpg(US)");
		}

		if (mCanbusData.m_RangeUint == 0) {
			listSelfstartingData.get(4).put("value", mCanbusData.m_RangeXuHang + "Km");
		} else {
			listSelfstartingData.get(4).put("value",
					mCanbusData.m_RangeXuHang + "mile");
		}

		adapterSelfstarting.notifyDataSetInvalidated();
		adapterSelfrefueling.notifyDataSetInvalidated();
		adapterLongrive.notifyDataSetInvalidated();
		setConsumersTextViewText();
	}

	String Avgdata(double dataIn) {
		dataIn = dataIn / 10;
		if (dataIn == 6553.5) {
			return "----";
		} else if (dataIn / 100 >= 1) {
			return (int) dataIn + "";
		} else {
			return dataIn + "";
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		if (canID == 0x0c) {
			RefreshDrivingData();
		} else if (canID == 0x0f) {
			RefreshConsumersInfoData();
		} else if (canID == 0x0e) {
			RefreshReportInfoData();
		} else if (canID == 0x0d) {
			RefreshStarStopInfoData();
		}
	}

	public void RefreshAll() {
		RefreshConsumersInfoData();
		RefreshDrivingData();
		RefreshReportInfoData();
		RefreshStarStopInfoData();
	}
}
