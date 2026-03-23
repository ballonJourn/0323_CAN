package com.hcn.autocan.ui.sync;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

/**
 * Created by xieyuguang
 * Date: 2020/12/31
 * Description:
 */
public class SyncFragment extends BaseFragment implements View.OnClickListener {

	Context mContext;
	View panelPhone,panelControl,threeButtons;
	CanDataBaseDecorder mDecoder;
	//
	Button btnUp, btnDown, btnOk, btnLeft, btnRight;
	Button btnNum1,btnNum2, btnNum3, btnNum4, btnNum5,
			btnNum6, btnNum7, btnNum8, btnNum9, btnNum0,
			btnStar, btnPound, btnCall, btnHang;
	Button btnSync1, btnSync2, btnSync3, btnSync4;
	Button btnInfo, btnShuff, btnMedia;
	ImageButton ibSpeech, ibPhone, ibAux, ibMenu, ibPrev, ibNext;
	ListView mListView;
	TextView screenInfo, screenInfoIcon;

	@Nullable
	@Override
	public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
			@Nullable Bundle savedInstanceState) {
		mDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
		return super.onCreateView(inflater, container, savedInstanceState);
	}

	@Override
	protected int setLayoutResouceId() {
		return R.layout.sync_hw_ford_layout;
	}

	@SuppressLint("ClickableViewAccessibility")
	@Override
	protected void initView() {
		mContext = CanApp.GetInstance().getApplicationContext();
		//UI固定逻辑
		panelPhone = findViewById(R.id.phone_panel);
		panelControl = findViewById(R.id.control_panel);
		findViewById(R.id.sync_phone).setOnClickListener(this);
		findViewById(R.id.sync_ctrl).setOnClickListener(this);
		//绑定控件
		btnUp = (Button) findViewById(R.id.sync_control_up);
		btnDown = (Button) findViewById(R.id.sync_control_down);
		btnLeft = (Button) findViewById(R.id.sync_control_left);
		btnRight = (Button) findViewById(R.id.sync_control_right);
		btnOk = (Button) findViewById(R.id.sync_control_ok);
		btnNum1 = (Button) findViewById(R.id.sync_num1);
		btnNum2 = (Button) findViewById(R.id.sync_num2);
		btnNum3 = (Button) findViewById(R.id.sync_num3);
		btnNum4 = (Button) findViewById(R.id.sync_num4);
		btnNum5 = (Button) findViewById(R.id.sync_num5);
		btnNum6 = (Button) findViewById(R.id.sync_num6);
		btnNum7 = (Button) findViewById(R.id.sync_num7);
		btnNum8 = (Button) findViewById(R.id.sync_num8);
		btnNum9 = (Button) findViewById(R.id.sync_num9);
		btnNum0 = (Button) findViewById(R.id.sync_num0);
		btnStar = (Button) findViewById(R.id.sync_star);
		btnPound = (Button) findViewById(R.id.sync_pound);
		btnCall = (Button) findViewById(R.id.sync_call);
		btnHang = (Button) findViewById(R.id.sync_hang);
		btnSync1 = (Button) findViewById(R.id.sync_btn1);
		btnSync2 = (Button) findViewById(R.id.sync_btn2);
		btnSync3 = (Button) findViewById(R.id.sync_btn3);
		btnSync4 = (Button) findViewById(R.id.sync_btn4);
		screenInfo = (TextView) findViewById(R.id.sync_screen);
		screenInfoIcon = (TextView) findViewById(R.id.sync_screen_icon);
		ibSpeech = (ImageButton) findViewById(R.id.sync_btm_voice);
		ibPhone = (ImageButton) findViewById(R.id.sync_btm_phone);
		ibAux = (ImageButton) findViewById(R.id.sync_btm_aux);
		ibMenu = (ImageButton) findViewById(R.id.sync_btm_menu);
		ibPrev = (ImageButton) findViewById(R.id.sync_btm_prev);
		ibNext = (ImageButton) findViewById(R.id.sync_btm_next);
		mListView = (ListView) findViewById(R.id.sync_list);
		//
		threeButtons = findViewById(R.id.layout_three_button);
		btnInfo  = findViewById(R.id.btn_info);
		btnShuff = findViewById(R.id.btn_shuff);
		btnMedia = findViewById(R.id.btn_media);
		//触摸事件传给decoder处理
		btnUp.setOnTouchListener(mTouchListener);
		btnDown.setOnTouchListener(mTouchListener);
		btnLeft.setOnTouchListener(mTouchListener);
		btnRight.setOnTouchListener(mTouchListener);
		btnOk.setOnTouchListener(mTouchListener);
		btnNum1.setOnTouchListener(mTouchListener);
		btnNum2.setOnTouchListener(mTouchListener);
		btnNum3.setOnTouchListener(mTouchListener);
		btnNum4.setOnTouchListener(mTouchListener);
		btnNum5.setOnTouchListener(mTouchListener);
		btnNum6.setOnTouchListener(mTouchListener);
		btnNum7.setOnTouchListener(mTouchListener);
		btnNum8.setOnTouchListener(mTouchListener);
		btnNum9.setOnTouchListener(mTouchListener);
		btnNum0.setOnTouchListener(mTouchListener);
		btnStar.setOnTouchListener(mTouchListener);
		btnPound.setOnTouchListener(mTouchListener);
		btnCall.setOnTouchListener(mTouchListener);
		btnHang.setOnTouchListener(mTouchListener);
		btnSync1.setOnTouchListener(mTouchListener);
		btnSync2.setOnTouchListener(mTouchListener);
		btnSync3.setOnTouchListener(mTouchListener);
		btnSync4.setOnTouchListener(mTouchListener);
		ibSpeech.setOnTouchListener(mTouchListener);
		ibPhone.setOnTouchListener(mTouchListener);
		ibAux.setOnTouchListener(mTouchListener);
		ibMenu.setOnTouchListener(mTouchListener);
		ibPrev.setOnTouchListener(mTouchListener);
		ibNext.setOnTouchListener(mTouchListener);
		btnInfo.setText("INFO");
		btnInfo.setOnTouchListener(mTouchListener);
		btnShuff.setText("SHUFF");
		btnShuff.setOnTouchListener(mTouchListener);
		btnMedia.setText("MEDIA");
		btnMedia.setOnTouchListener(mTouchListener);
	}

	@Override
	protected void initData(Bundle arguments) {
		Refresh(CanBaseData.CanSetUIType2, 0);
	}

	@Override
	public void Refresh(int type, int canID) {
		if(type==CanBaseData.CanSetUIType2 && mDecoder!=null && mDecoder.getSyncData()!=null){
			SyncData data = mDecoder.getSyncData();
			if(!data.isHasSyncThreeBtn()){
				threeButtons.setVisibility(View.INVISIBLE);
			}
			btnSync1.setText(data.getSyncBtnText1());
			btnSync2.setText(data.getSyncBtnText2());
			btnSync3.setText(data.getSyncBtnText3());
			btnSync4.setText(data.getSyncBtnText4());
			screenInfo.setText(data.getSyncScreen());
			if (data.getSyncScreenIcon() == 0) {
				screenInfoIcon.setBackground(null);
			}else {
				screenInfoIcon.setBackgroundResource(data.getSyncScreenIcon());
			}
			//
			SyncItemAdapter adapter = new SyncItemAdapter(mContext, data.getSyncItemArray());
			mListView.setAdapter(adapter);
			mListView.setOnItemClickListener(mClickListener);
		}
	}

	@Override
	public void onClick(View view) {
		switch (view.getId()){
			case R.id.sync_phone:
				panelPhone.setVisibility(View.VISIBLE);
				panelControl.setVisibility(View.GONE);
				break;
			case R.id.sync_ctrl:
				panelPhone.setVisibility(View.GONE);
				panelControl.setVisibility(View.VISIBLE);
				break;
		}
	}

	private final View.OnTouchListener mTouchListener = new View.OnTouchListener() {
		@Override
		public boolean onTouch(View view, MotionEvent motionEvent) {
			if(mDecoder != null){
				mDecoder.onTouchSyncEvent(view, motionEvent);
			}
			return false;
		}
	};

	private final AdapterView.OnItemClickListener mClickListener = new AdapterView.OnItemClickListener() {
		@Override
		public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
			if(mDecoder != null){
				mDecoder.onClickSyncItem(position);
				//点击后跑马灯效果,需要数据刷新才恢复
//				SyncItemAdapter.ViewHolder holder = (SyncItemAdapter.ViewHolder) view.getTag();
//				if(holder != null) {
//					TextView tv = holder.textContent;
//					tv.setFocusable(true);
//					tv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
//					tv.setSingleLine(true);//设置单行显示
//					tv.setHorizontallyScrolling(true);//横向滚动
//					tv.setMarqueeRepeatLimit(-1);//滚动一次1,-1是无线滚动
//					tv.setSelected(true);//开始滚
//				}
			}
		}
	};

	//HOME直接进SYNC,RootFragment切入SYNC
	public void enterSyncFragment(){
		if(mDecoder == null){
			mDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
		}
		mDecoder.onSyncFragmentIn();
	}

	//mCurrentFragment为SYNC时按HOME的情形
	public void exitSyncFragment(){
		if(mDecoder == null){
			mDecoder = CanApp.GetInstance().getCanService().getBaseDecorder();
		}
		mDecoder.onSyncFragmentOut();
	}

	@Override
	public boolean OnSystemKeyDown(int keyCode, KeyEvent event) {
		//CanActivity返回键回调到这里,隐藏SyncFragment,跳回RootFragment
		if(mDecoder != null){
			mDecoder.onSyncFragmentOut();
		}
		return super.OnSystemKeyDown(keyCode, event);
	}
}
