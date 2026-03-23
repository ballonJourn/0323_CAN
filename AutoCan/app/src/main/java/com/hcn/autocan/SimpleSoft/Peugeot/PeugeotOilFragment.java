package com.hcn.autocan.SimpleSoft.Peugeot;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class PeugeotOilFragment extends BaseFragment implements OnClickListener{
	private byte mCurrentOilPage = 0x00;
	// //PAGE0
	private TextView mTvPage0 = null;
	private TextView textHundredOilPage0 = null;
	private TextView textSurplusOilDistance = null;
	private TextView textHundredOilPage0Uint = null;
	private TextView textStarStopFunTime = null;
	// //PAGE1
	private TextView mTvPage1 = null;
	private TextView textHundredOilPage1 = null;
	private TextView textSpeedPage1 = null;
	private TextView textDestDistancePage1 = null;
	private TextView textHundredOilPage1Uint = null;
	// //PAGE2
	private TextView mTvPage2 = null;
	private TextView textHundredOilPage2 = null;
	private TextView textSpeedPage2 = null;
	private TextView textDestDistancePage2 = null;
	private TextView textHundredOilPage2Uint = null;
	// //��հ���
	private Button btnClear1 = null;
	private Button btnClear2 = null;

	private String strErrorData = "--.-";
	CanbusData_Peugeot canBusData = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeotoil;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			canBusData = (CanbusData_Peugeot) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		mTvPage0 = findViewById(R.id.CarPage1);
		mTvPage0.setOnClickListener(this);
		mTvPage1 = findViewById(R.id.CarPage2);
		mTvPage1.setOnClickListener(this);
		mTvPage2 = findViewById(R.id.CarPage3);
		mTvPage2.setOnClickListener(this);

		textHundredOilPage0 = findViewById(R.id.HundredOil1_Data);
		textHundredOilPage1 = findViewById(R.id.HundredOil2_Data);
		textHundredOilPage2 = findViewById(R.id.HundredOil3_Data);
		textHundredOilPage0Uint = findViewById(R.id.HundredOil1_Unit);
		textHundredOilPage1Uint = findViewById(R.id.HundredOil2_Uint);
		textHundredOilPage2Uint = findViewById(R.id.HundredOil3_Uint);
		textSurplusOilDistance = findViewById(R.id.SurplusOilDis_Data);
		textSpeedPage1 = findViewById(R.id.CarSpeed1_Data);
		textSpeedPage2 = findViewById(R.id.CarSpeed2_Data);
		textDestDistancePage1 = findViewById(R.id.DestDistanc2_Data);
		textDestDistancePage2 = findViewById(R.id.DestDistanc3_Data);

		textStarStopFunTime = findViewById(R.id.StarStopFunTimes);

		btnClear1 = findViewById(R.id.BtnClear1);
		btnClear1.setOnClickListener(this);

		btnClear2 = findViewById(R.id.BtnClear2);
		btnClear2.setOnClickListener(this);
	}
	
	@Override
	public void onClick(View arg0) {
		// TODO Auto-generated method stub
		if (arg0==btnClear1) {
			if (mActivity.getCanService() != null) {
				mCurrentOilPage = 0x01;
				SendPageNumToCan(mCurrentOilPage, true);
			}
		}else if (arg0==btnClear2) {
			if (mActivity.getCanService() != null) {
				mCurrentOilPage = 0x02;
				SendPageNumToCan(mCurrentOilPage, true);
			}
		}else if (arg0==mTvPage0) {
			mCurrentOilPage = 0;
			SendPageNumToCan(mCurrentOilPage, false);
		}else if (arg0==mTvPage1) {
			mCurrentOilPage = 1;
			SendPageNumToCan(mCurrentOilPage, false);
		}else if (arg0==mTvPage2) {
			mCurrentOilPage = 2;
			SendPageNumToCan(mCurrentOilPage, false);
		}
	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		SendPageNumToCan(mCurrentOilPage, true);
		Refresh(CanBaseData.CanOilType, 0x00);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			Refresh(CanBaseData.CanOilType, 0x00);
		}
	}

	public void UpdatePage0Data() {
		// //�ٹ����ͺ�
		String strHunOil0 = "0.0";
		if (canBusData.m_dHundredOilPage0 < 0
				|| canBusData.m_dHundredOilPage0 > 300) {
			textHundredOilPage0.setText(strErrorData);
		} else if (canBusData.m_dHundredOilPage0 == 0) {

			textHundredOilPage0.setText("0.0");
		} else {
			switch (canBusData.itemData[canBusData.OilUnit][6]) {
			case 1: {
				strHunOil0 = strHunOil0.format("%.1f",
						canBusData.m_dHundredOilPage0 / 10);
				textHundredOilPage0.setText(strHunOil0);
			}
				break;
			case 2: {
				strHunOil0 = strHunOil0.format("%.1f",
						235.2156 / (canBusData.m_dHundredOilPage0 / 10));
				textHundredOilPage0.setText(strHunOil0);
			}
				break;
			case 0: {
				strHunOil0 = strHunOil0.format("%.1f",
						100 / (canBusData.m_dHundredOilPage0 / 10));
				textHundredOilPage0.setText(strHunOil0);
			}
				break;
			}
		}
		// //ʣ����������ʻ���
		if (canBusData.m_nSurplusOilDistance <= 0) {
			textSurplusOilDistance.setText("0");
		} else if (canBusData.m_nSurplusOilDistance > 2000) {
			textSurplusOilDistance.setText(strErrorData);
		} else {
			String strSurplusOilDistance = "0";
			strSurplusOilDistance = strSurplusOilDistance.format("%d",
					canBusData.m_nSurplusOilDistance);
			textSurplusOilDistance.setText(strSurplusOilDistance);
		}

		String strStarTime = "--:--";
		if (canBusData.m_bStarStopFunMin > 0x3B
				|| canBusData.m_bStarStopFunSec > 0x3B) {
			strStarTime = "--:--";
		} else if (canBusData.m_bStarStopFunHour <= 0x00
				|| canBusData.m_bStarStopFunHour > 3) {
			strStarTime = String.format("%02d:%02d",
					canBusData.m_bStarStopFunMin, canBusData.m_bStarStopFunSec);
		} else {
			strStarTime = String.format("%02d:%02d:%02d",
					canBusData.m_bStarStopFunHour,
					canBusData.m_bStarStopFunMin, canBusData.m_bStarStopFunSec);
		}

		textStarStopFunTime.setText(strStarTime);

	}

	// //ˢ��PAGE1��������
	public void UpdatePage1Data() {
		// //�ٹ����ͺ�
		String strHunOil1 = "0.0";
		if (canBusData.m_dHundredOilPage1 < 0
				|| canBusData.m_dHundredOilPage1 > 300) {
			textHundredOilPage0.setText(strErrorData);
		} else if (canBusData.m_dHundredOilPage1 == 0) {

			textHundredOilPage1.setText("0.0");
		} else {
			switch (canBusData.itemData[canBusData.OilUnit][6]) {
			case 1: {
				strHunOil1 = strHunOil1.format("%.1f",
						canBusData.m_dHundredOilPage1 / 10);
				textHundredOilPage1.setText(strHunOil1);
			}
				break;
			case 2: {
				strHunOil1 = strHunOil1.format("%.1f",
						235.2156 / (canBusData.m_dHundredOilPage1 / 10));
				textHundredOilPage1.setText(strHunOil1);
			}
				break;
			case 0: {
				strHunOil1 = strHunOil1.format("%.1f",
						100 / (canBusData.m_dHundredOilPage1 / 10));
				textHundredOilPage1.setText(strHunOil1);
			}
				break;
			}
		}
		// //��ǰʱ��
		if (canBusData.m_nSpeedPage1 < 0 || canBusData.m_nSpeedPage1 > 250) {
			textSpeedPage1.setText(strErrorData);
		} else {
			String strSpeedPage1 = "0";
			strSpeedPage1 = strSpeedPage1
					.format("%d", canBusData.m_nSpeedPage1);
			textSpeedPage1.setText(strSpeedPage1);
		}
		// //�ۼ���ʻ���
		if (canBusData.m_nDestDistancePage1 < 0
				|| canBusData.m_nDestDistancePage1 > 9999) {
			textDestDistancePage1.setText(strErrorData);
		} else {
			String strDestDistancePage1 = "0";
			strDestDistancePage1 = strDestDistancePage1.format("%d",
					canBusData.m_nDestDistancePage1);
			textDestDistancePage1.setText(strDestDistancePage1);
		}

	}

	// //ˢ��PAGE2��������
	public void UpdatePage2Data() {
		// //�ٹ����ͺ�
		String strHunOil2 = "0.0";
		if (canBusData.m_dHundredOilPage2 < 0
				|| canBusData.m_dHundredOilPage2 > 300) {
			textHundredOilPage0.setText(strErrorData);
		} else if (canBusData.m_dHundredOilPage2 == 0) {

			textHundredOilPage2.setText("0.0");
		} else {
			switch (canBusData.itemData[canBusData.OilUnit][6]) {
			case 1: {
				strHunOil2 = strHunOil2.format("%.1f",
						canBusData.m_dHundredOilPage2 / 10);
				textHundredOilPage2.setText(strHunOil2);
			}
				break;
			case 2: {
				strHunOil2 = strHunOil2.format("%.1f",
						235.2156 / (canBusData.m_dHundredOilPage2 / 10));
				textHundredOilPage2.setText(strHunOil2);
			}
				break;
			case 0: {
				strHunOil2 = strHunOil2.format("%.1f",
						100 / (canBusData.m_dHundredOilPage2 / 10));
				textHundredOilPage2.setText(strHunOil2);
			}
				break;
			}
		}
		// //��ǰʱ��
		if (canBusData.m_nSpeedPage2 < 0 || canBusData.m_nSpeedPage2 > 250) {
			textSpeedPage2.setText(strErrorData);
		} else {
			String strSpeedPage2 = "0";
			strSpeedPage2 = strSpeedPage2
					.format("%d", canBusData.m_nSpeedPage2);
			textSpeedPage2.setText(strSpeedPage2);
		}
		// //�ۼ���ʻ���
		if (canBusData.m_nDestDistancePage2 < 0
				|| canBusData.m_nDestDistancePage2 > 9999) {
			textDestDistancePage2.setText(strErrorData);
		} else {
			String strDestDistancePage2 = "0";
			strDestDistancePage2 = strDestDistancePage2.format("%d",
					canBusData.m_nDestDistancePage2);
			textDestDistancePage2.setText(strDestDistancePage2);
		}

	}

	// //ˢ�µ�λ
	public void UpdatePageOilUnit() {
		if (canBusData.itemData[canBusData.OilUnit][6] == 0x01) {
			textHundredOilPage0Uint.setText(R.string.L100km);
			textHundredOilPage1Uint.setText(R.string.L100km);
			textHundredOilPage2Uint.setText(R.string.L100km);

		} else if (canBusData.itemData[canBusData.OilUnit][6] == 0x02) {
			textHundredOilPage0Uint.setText(R.string.honda_mpg);
			textHundredOilPage1Uint.setText(R.string.honda_mpg);
			textHundredOilPage2Uint.setText(R.string.honda_mpg);

		} else if (canBusData.itemData[canBusData.OilUnit][6] == 0x00) {
			textHundredOilPage0Uint.setText(R.string.kmL);
			textHundredOilPage1Uint.setText(R.string.kmL);
			textHundredOilPage2Uint.setText(R.string.kmL);

		}

	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanOilType == type && canBusData != null) {
			UpdatePage0Data();
			UpdatePage1Data();
			UpdatePage2Data();
			UpdatePageOilUnit();
		} else if (type == CanBaseData.ServiceConnected) {
			canBusData = (CanbusData_Peugeot) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
			if (canBusData != null) {
				SendPageNumToCan(mCurrentOilPage, false);
				UpdatePage0Data();
				UpdatePage1Data();
				UpdatePage2Data();
				UpdatePageOilUnit();
			}
		} else if (type == CanBaseData.CanSWCKeyType) {
			if (canID == PeugeotDataDecorder.KEY_PAGE_SW_CLICK) {// Page_sw按键
				mCurrentOilPage = (byte) ((++mCurrentOilPage) % 0x03);
				SendPageNumToCan(mCurrentOilPage, false);
			}else if(canID == PeugeotDataDecorder.KEY_PAGE_SW_LONG_PRESS){// Page_sw按键长按
				SendPageNumToCan(mCurrentOilPage, true);//长按清油耗
			}
		}
	}

	private void SendPageNumToCan(byte pagenum, boolean bClear) {
		if (mActivity.getCanService() == null) {
			return;
		}

		switch (pagenum) {
		case 0x00:
			mTvPage0.setTextColor(Color.BLUE);
			mTvPage1.setTextColor(Color.WHITE);
			mTvPage2.setTextColor(Color.WHITE);
			break;
		case 0x01:
			mTvPage0.setTextColor(Color.WHITE);
			mTvPage1.setTextColor(Color.BLUE);
			mTvPage2.setTextColor(Color.WHITE);
			if (bClear) {
				mActivity
				.getCanService()
				.getBaseDecorder()
				.SendData(PeugeotDataDecorder.SendType.CAR_MSG_MCU_PRM,
						(pagenum | 0x40), 0);
			}
			break;
		case 0x02:
			mTvPage0.setTextColor(Color.WHITE);
			mTvPage1.setTextColor(Color.WHITE);
			mTvPage2.setTextColor(Color.BLUE);
			if (bClear) {
				mActivity
				.getCanService()
				.getBaseDecorder()
				.SendData(PeugeotDataDecorder.SendType.CAR_MSG_MCU_PRM,
						(pagenum | 0x20), 0);
			}
			break;

		default:
			break;
		}
		if (!bClear) {
			mActivity
			.getCanService()
			.getBaseDecorder()
			.SendData(PeugeotDataDecorder.SendType.CAR_MSG_MCU_PRM,
					pagenum, 0);
		}
	}
}
