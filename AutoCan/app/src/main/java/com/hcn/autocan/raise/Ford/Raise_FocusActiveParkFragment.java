package com.hcn.autocan.raise.Ford;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Raise_FocusActiveParkFragment extends BaseFragment {
	private ImageView mCarBk = null;
	private ImageView mLeftTopWall = null;
	private ImageView mLeftBottomWall = null;
	private ImageView mRightTopWall = null;
	private ImageView mRightBottomWall = null;
	private ImageView mLeftMidImage = null;
	private ImageView mRightMidImage = null;
	private TextView mMainTextView = null;
	private TextView mMsgBoxTextView = null;
	private CanData_Raise_Ford mData_Focus = null;
	private Handler mMsgBoxHandler=new Handler(){

		@Override
		public void handleMessage(Message msg) {
			// TODO Auto-generated method stub
			super.handleMessage(msg);
			if (msg.what==0x01) {
				mMsgBoxHandler.removeMessages(0x01);
				HideMsgBox();
			}
		}
		
	};

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mCarBk = (ImageView)findViewById(R.id.carbk);
		mLeftTopWall = (ImageView)findViewById(R.id.left_top_wall);
		mLeftBottomWall = (ImageView)findViewById(R.id.left_bottom_wall);
		mRightTopWall = (ImageView)findViewById(R.id.right_top_wall);
		mRightBottomWall = (ImageView)findViewById(R.id.right_bottom_wall);
		mLeftMidImage = (ImageView)findViewById(R.id.left_mid_image);
		mRightMidImage = (ImageView)findViewById(R.id.right_mid_image);
		mMainTextView = (TextView)findViewById(R.id.mainText);
		mMsgBoxTextView = (TextView)findViewById(R.id.msgbox);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			mData_Focus = (CanData_Raise_Ford) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		if (mData_Focus!=null) {
			Update();
		}
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.focus_active_park_fragment;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type==CanBaseData.CanSetUIType2) {
			Update();
		}else if (type==CanBaseData.ServiceConnected) {
			if (mActivity.getCanService() != null) {
				mData_Focus = (CanData_Raise_Ford) mActivity.getCanService()
						.getBaseDecorder().getCanbusData();
			}
			Update();
		}
	}

	public void Update(){
		if (mData_Focus != null) {
			switch (mData_Focus.mActiveParkStatus) {
			case 0x01:
				HideMsgBox();
				mMainTextView.setText(R.string.FordActiveParkStatus1);
				mCarBk.setImageResource(R.drawable.ford_active_park1);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(0);
				break;
			case 0x02:
				ShowMsgBox(R.string.FordActiveParkStatus2);
				break;
			case 0x03:
				ShowMsgBox(R.string.FordActiveParkStatus3);
				break;
			case 0x04:
				mMainTextView.setText(R.string.FordActiveParkStatus4);
				mCarBk.setImageResource(R.drawable.ford_active_park1);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(0);
				break;
			case 0x05:
				mMainTextView.setText(R.string.FordActiveParkStatus4);
				mCarBk.setImageResource(R.drawable.ford_active_park2);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(0);
				break;
			case 0x06:
				ShowMsgBox(R.string.FordActiveParkStatus6);
				break;
			case 0x07:
			case 0x09:
				mMainTextView.setText(R.string.FordActiveParkStatus7);
				mCarBk.setImageResource(R.drawable.ford_active_park3);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(R.drawable.ford_ok);
				mRightMidImage.setImageResource(R.drawable.ford_up);
				break;
			case 0x08:
			case 0x0A:
				mMainTextView.setText(R.string.FordActiveParkStatus7);
				mCarBk.setImageResource(R.drawable.ford_active_park3);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mLeftMidImage.setImageResource(R.drawable.ford_up);
				mRightMidImage.setImageResource(R.drawable.ford_ok);
				break;
			case 0x0B:
				mMainTextView.setText(R.string.FordActiveParkStatusB);
				mCarBk.setImageResource(R.drawable.ford_active_park4);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_stop);
				break;
			case 0x0C:
				mMainTextView.setText(R.string.FordActiveParkStatusB);
				mCarBk.setImageResource(R.drawable.ford_active_park4);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mLeftMidImage.setImageResource(R.drawable.ford_stop);
				mRightMidImage.setImageResource(0);
				break;
			case 0x0D:
				mMainTextView.setText(R.string.FordActiveParkStatusD);
				mCarBk.setImageResource(R.drawable.ford_active_park4);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_stop);
				break;
			case 0x0E:
				mMainTextView.setText(R.string.FordActiveParkStatusD);
				mCarBk.setImageResource(R.drawable.ford_active_park4);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mLeftMidImage.setImageResource(R.drawable.ford_stop);
				mRightMidImage.setImageResource(0);
				break;
			case 0x0F:
			case 0x11:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park5);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(0);
				break;
			case 0x10:
			case 0x12:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park6);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(0);
				break;
			case 0x13:
				mMainTextView.setText(R.string.FordActiveParkStatus13);
				mCarBk.setImageResource(R.drawable.ford_active_park8);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_stop);
				break;
			case 0x14:
				mMainTextView.setText(R.string.FordActiveParkStatus13);
				mCarBk.setImageResource(R.drawable.ford_active_park7);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mLeftMidImage.setImageResource(R.drawable.ford_stop);
				mRightMidImage.setImageResource(0);
				break;
			case 0x15:
			case 0x23:
				mMainTextView.setText(R.string.FordActiveParkStatus13);
				mCarBk.setImageResource(R.drawable.ford_active_park9);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_up);
				break;
			case 0x16:
			case 0x24:
				mMainTextView.setText(R.string.FordActiveParkStatus13);
				mCarBk.setImageResource(R.drawable.ford_active_park10);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mLeftMidImage.setImageResource(R.drawable.ford_up);
				mRightMidImage.setImageResource(0);
				break;
			case 0x17:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park8);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_p);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_stop);
				break;
			case 0x18:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park7);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_p);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_n);
				mLeftMidImage.setImageResource(R.drawable.ford_stop);
				mRightMidImage.setImageResource(0);
				break;
			case 0x19:
			case 0x25:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park11);
				mLeftTopWall.setImageResource(R.drawable.ford_upwall_n);
				mLeftBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mRightTopWall.setImageResource(0);
				mRightBottomWall.setImageResource(0);
				mLeftMidImage.setImageResource(0);
				mRightMidImage.setImageResource(R.drawable.ford_down);
				break;
			case 0x1A:
			case 0x26:
				mMainTextView.setText(R.string.FordActiveParkStatusF);
				mCarBk.setImageResource(R.drawable.ford_active_park12);
				mLeftTopWall.setImageResource(0);
				mLeftBottomWall.setImageResource(0);
				mRightTopWall.setImageResource(R.drawable.ford_upwall_n);
				mRightBottomWall.setImageResource(R.drawable.ford_downwall_p);
				mLeftMidImage.setImageResource(R.drawable.ford_down);
				mRightMidImage.setImageResource(0);
				break;
			case 0x1B:
				ShowMsgBox(R.string.FordActiveParkStatus1B);
				break;
			case 0x1C:
				ShowMsgBox(R.string.FordActiveParkStatus1C);
				break;
			case 0x1D:
			case 0x27:
				ShowMsgBox(R.string.FordActiveParkStatus1D);
				break;
			case 0x1E:
				ShowMsgBox(R.string.FordActiveParkStatus1E);
				break;
			case 0x1F:
				ShowMsgBox(R.string.FordActiveParkStatus1F);
				break;
			case 0x20:
				ShowMsgBox(R.string.FordActiveParkStatus20);
				break;
			case 0x21:
				ShowMsgBox(R.string.FordActiveParkStatus21);
				break;
			case 0x22:
				ShowMsgBox(R.string.FordActiveParkStatus22);
				break;
			default:
				break;
			}
		}
	}
	
	public void ShowMsgBox(int stringID){
		mMsgBoxTextView.setText(stringID);
		mMsgBoxTextView.setVisibility(View.VISIBLE);
		mMsgBoxHandler.removeMessages(0x01);
		mMsgBoxHandler.sendEmptyMessageDelayed(0x01, 5000);
	}
	
	public void HideMsgBox(){
		mMsgBoxHandler.removeMessages(0x01);
		mMsgBoxTextView.setVisibility(View.INVISIBLE);
	}
}
