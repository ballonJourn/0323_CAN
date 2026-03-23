package com.hcn.autocan.ui.eq;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class UIEQFragment extends BaseFragment implements View.OnClickListener,
		AdapterView.OnItemSelectedListener {
	private EqBalanceView mBalanceView=null;
	private VerticalSeekBar mTreSeekBar=null;
	private VerticalSeekBar mMidSeekBar=null;
	private VerticalSeekBar mBassSeekBar=null;
	private VerticalSeekBar mBoomSeekBar=null;
	private VerticalSeekBar mAlcSeekBar=null;
	private UIEQDataInfo mDataInfo = null;
	private VerticalSeekBar VolSeekBar =null;

	private static final String TAG = UIEQFragment.class.getSimpleName();
	private TextView tv_mute;
	private TextView tv_SurroundSound;
	private TextView 	 TextTRE;
	private TextView 	 TextMid;
	private TextView 	 TextBass;
	private TextView 	 TextBoom;
	private TextView tv_on_off_temp;

	private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub, btn_bass_add, btn_bass_sub,
			btn_balance_left, btn_balance_right, btn_balance_up, btn_balance_down;
	private Button btn_boom_add;
	private Button btn_boom_sub;
	private Button btn_reset;
	private Button btn_reset_all;
	private LinearLayout layout_boom;
	private LinearLayout layout_mid;

	private Button btn_vol_add, btn_vol_sub;

	private LinearLayout layout_alc;
	private Button btn_alc_add, btn_alc_sub;
	private TextView textALC;

	private TextView tv_SpeedOfLinkageVlue;
	private Button btn_SpeedOfLinkageAdd, btn_SpeedOfLinkageSub;
	private Spinner spAcoustic;
	private TextView tvOtherMessage;
	private Button btnOtherSet;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.ui_eq_fragment;
	}

	@Override
	protected void initView() {
		if (CanApp.GetInstance().getCanService()!=null) {
			mDataInfo= (UIEQDataInfo) CanApp.GetInstance().getCanService().getBaseDecorder().getPageDataInfo();
		}
		tv_mute = findViewById(R.id.tv_mute);
		tv_mute.setText(mDataInfo.title_Mute);
		tv_mute.setOnClickListener(this);
		if (mDataInfo.m_bHaveMute) {
			tv_mute.setVisibility(View.VISIBLE);
		}
		else {
			tv_mute.setVisibility(View.GONE);
		}

		tvOtherMessage = findViewById(R.id.other_message);

		TextTRE = findViewById(R.id.TextTRE);
		TextMid = findViewById(R.id.TextMid);
		TextBass = findViewById(R.id.TextBass);
		TextBoom = findViewById(R.id.TextBoom);
		textALC = findViewById(R.id.title_alc);
		tv_on_off_temp = findViewById(R.id.tv_on_off_temp);
		tv_on_off_temp.setText(getString(mDataInfo.title_OffOn));
		if (mDataInfo.m_bHaveOnOffTemp) {
			tv_on_off_temp.setVisibility(View.VISIBLE);
			tv_on_off_temp.setOnClickListener(this);
		}
		else {
			tv_on_off_temp.setVisibility(View.GONE);
		}


		tv_SurroundSound = findViewById(R.id.tv_SurroundSound);
		tv_SurroundSound.setText(getString(mDataInfo.title_Surround));
		if (mDataInfo.m_bHaveSurroundSound) {
			tv_SurroundSound.setVisibility(View.VISIBLE);
			tv_SurroundSound.setOnClickListener(this);
		}
		else {
			tv_SurroundSound.setVisibility(View.GONE);
		}

		spAcoustic = findViewById(R.id.sp_acoustic);
		if(mDataInfo.m_bHaveSpinnerAcoustic){
			spAcoustic.setVisibility(View.VISIBLE);
			spAcoustic.setOnItemSelectedListener(this);
		}else{
			spAcoustic.setVisibility(View.GONE);
		}

		btnOtherSet = findViewById(R.id.other_button);
		if(btnOtherSet != null){
			if(mDataInfo.m_bHaveOtherSettting) {
				btnOtherSet.setVisibility(View.VISIBLE);
				btnOtherSet.setOnClickListener(this);
			}else{
				btnOtherSet.setVisibility(View.GONE);
			}
		}

		btn_SpeedOfLinkageAdd= (Button)findViewById(R.id.btn_speed_add);
		btn_SpeedOfLinkageSub = (Button)findViewById(R.id.btn_speed_sub);
		tv_SpeedOfLinkageVlue = findViewById(R.id.SpeedOfLinkageVlue);

		TextView titleSpeedOfLinkage = (TextView)findViewById(R.id.SpeedOfLinkage);
		titleSpeedOfLinkage.setText(getString(mDataInfo.title_SpeedOfLinkgae));

		TextView titleVolume = (TextView)findViewById(R.id.volume);
		titleVolume.setText(getString(mDataInfo.title_Volume));

		if (mDataInfo.m_bHaveSpeedOfLinkage) {
			btn_SpeedOfLinkageAdd.setOnClickListener(this);
			btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
			tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
			btn_SpeedOfLinkageSub.setOnClickListener(this);
			btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
		}
		else {
			btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
			tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
			btn_SpeedOfLinkageSub.setVisibility(View.GONE);
		}

		layout_boom=(LinearLayout)findViewById(R.id.layout_boom);
		if(mDataInfo.m_bHaveBoom) {
			layout_boom.setVisibility(View.VISIBLE);
		}else {
			layout_boom.setVisibility(View.GONE);
		}

		layout_mid=(LinearLayout)findViewById(R.id.layout_mid);
		if(mDataInfo.m_bHaveMid) {
			layout_mid.setVisibility(View.VISIBLE);
		}else {
			layout_mid.setVisibility(View.GONE);
		}

		layout_alc=(LinearLayout)findViewById(R.id.layout_alc);
		if(mDataInfo.m_bHaveALC) {
			layout_alc.setVisibility(View.VISIBLE);
		}else {
			layout_alc.setVisibility(View.GONE);
		}

		mBalanceView=findViewById(R.id.ToyotaBalance);
		mBalanceView.setmBalanceDepth(mDataInfo.m_bMaxBalance);

		mTreSeekBar=findViewById(R.id.TreSeekBar);
		mTreSeekBar.setMax(mDataInfo.m_bMaxTre);
		mTreSeekBar.setEnabled(false);
		mBoomSeekBar=(VerticalSeekBar)findViewById(R.id.BoomSeekBar);
		mBoomSeekBar.setMax(mDataInfo.m_bMaxBoom);
		mBoomSeekBar.setEnabled(false);

		mAlcSeekBar=(VerticalSeekBar)findViewById(R.id.ALCSeekBar);
		mAlcSeekBar.setMax(mDataInfo.m_bMaxALC);
		mAlcSeekBar.setEnabled(false);

		mMidSeekBar=findViewById(R.id.MidSeekBar);
		mMidSeekBar.setMax(mDataInfo.m_bMaxMid);
		mMidSeekBar.setEnabled(false);
		mBassSeekBar=findViewById(R.id.BassSeekBar);
		mBassSeekBar.setMax(mDataInfo.m_bMaxBass);
		mBassSeekBar.setEnabled(false);
		((TextView)findViewById(R.id.eq_scaleMax)).setText(mDataInfo.m_bMaxBass/2+"");
		((TextView)findViewById(R.id.eq_scaleMid)).setText("0");
		((TextView)findViewById(R.id.eq_scaleMin)).setText(-1*mDataInfo.m_bMaxBass/2+"");

		VolSeekBar = findViewById(R.id.VolSeekBar);
		VolSeekBar.setEnabled(false);
		VolSeekBar.setMax(mDataInfo.m_bMaxCurrVol);

		btn_treb_add = findViewById(R.id.btn_treb_add);
		btn_treb_add.setOnClickListener(this);
		btn_treb_sub = findViewById(R.id.btn_treb_sub);
		btn_treb_sub.setOnClickListener(this);
		btn_boom_add=findViewById(R.id.btn_boom_add);
		btn_boom_add.setOnClickListener(this);
		btn_boom_sub=findViewById(R.id.btn_boom_sub);
		btn_boom_sub.setOnClickListener(this);
		btn_alc_add =findViewById(R.id.btn_alc_add);
		btn_alc_add.setOnClickListener(this);
		btn_alc_sub =findViewById(R.id.btn_alc_sub);
		btn_alc_sub.setOnClickListener(this);

		btn_reset=findViewById(R.id.btn_reset_eq);
		btn_reset.setOnClickListener(this);
		if(mDataInfo.m_bHaveReset) {
			btn_reset.setVisibility(View.VISIBLE);
		}else {
			btn_reset.setVisibility(View.GONE);
		}

		btn_reset_all=findViewById(R.id.btn_reset_all);
		btn_reset_all.setOnClickListener(this);
		if(mDataInfo.m_bHaveResetAll) {
			btn_reset_all.setVisibility(View.VISIBLE);
		}else {
			btn_reset_all.setVisibility(View.GONE);
		}

		btn_mid_add = findViewById(R.id.btn_mid_add);
		btn_mid_add.setOnClickListener(this);
		btn_mid_sub = findViewById(R.id.btn_mid_sub);
		btn_mid_sub.setOnClickListener(this);
		btn_bass_add = findViewById(R.id.btn_bass_add);
		btn_bass_add.setOnClickListener(this);
		btn_bass_sub = findViewById(R.id.btn_bass_sub);
		btn_bass_sub.setOnClickListener(this);
		btn_balance_left = findViewById(R.id.btn_balance_left);
		btn_balance_left.setOnClickListener(this);
		btn_balance_right = findViewById(R.id.btn_balance_right);
		btn_balance_right.setOnClickListener(this);
		btn_balance_up = findViewById(R.id.btn_balance_up);
		btn_balance_up.setOnClickListener(this);
		btn_balance_down = findViewById(R.id.btn_balance_down);
		btn_balance_down.setOnClickListener(this);

		btn_vol_add = findViewById(R.id.btn_vol_add);
		btn_vol_add.setOnClickListener(this);
		btn_vol_sub = findViewById(R.id.btn_vol_sub);
		btn_vol_sub.setOnClickListener(this);

		if(mDataInfo.m_bSubwooferInsteadVol){
			((TextView) findViewById(R.id.vol_scale_mid)).setText("0");
			((TextView) findViewById(R.id.vol_scale_max)).setText("" + mDataInfo.m_bMaxCurrVol/2);
			((TextView) findViewById(R.id.vol_scale_min)).setText("-"+ mDataInfo.m_bMaxCurrVol/2);
		}else {
			((TextView) findViewById(R.id.vol_scale_mid)).setText("" + mDataInfo.m_bMedCurrVol);
			((TextView) findViewById(R.id.vol_scale_max)).setText("" + mDataInfo.m_bMaxCurrVol);
			((TextView) findViewById(R.id.vol_scale_min)).setText("0");
		}

		LinearLayout layoutVol = findViewById(R.id.layout_vol);
		View layoutVolText = findViewById(R.id.layout_text_vol);
		if (mDataInfo.m_bHaveVol) {
			layoutVol.setVisibility(View.VISIBLE);
			layoutVolText.setVisibility(View.VISIBLE);
		}else{
			layoutVol.setVisibility(View.INVISIBLE);
			layoutVolText.setVisibility(View.INVISIBLE);
		}


		updateEQ();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	public void updateEQ(){
		//
		if(getActivity() == null
				|| mDataInfo == null
				|| CanApp.GetInstance().getCanService() == null){
			return;
		}

		if(mDataInfo.m_bTre==mDataInfo.m_bMinTre) {
			mTreSeekBar.setProgress(0);
		}else {
			mTreSeekBar.setProgress(mDataInfo.m_bTre);
		}
		if(mDataInfo.m_bMid==mDataInfo.m_bMinMid) {
			mMidSeekBar.setProgress(0);
		}else{
			mMidSeekBar.setProgress(mDataInfo.m_bMid);
		}
		if(mDataInfo.m_bBass==mDataInfo.m_bMinBass) {
			mBassSeekBar.setProgress(0);
		}else{
			mBassSeekBar.setProgress(mDataInfo.m_bBass);
		}

		if(mDataInfo.m_bCurrVol==mDataInfo.m_bMinVol) {
			VolSeekBar.setProgress(0);
		}else {
			VolSeekBar.setProgress(mDataInfo.m_bCurrVol);
		}

		int temp_boom=mDataInfo.m_bBoom;
		if(mDataInfo.m_bBoom==mDataInfo.m_bMinBoom) {
			temp_boom=0;
		}
		mBoomSeekBar.setProgress(temp_boom);

		int temp_alc=mDataInfo.m_bALC;
		if(mDataInfo.m_bALC==mDataInfo.m_bMinALC) {
			temp_alc=0;
		}
		mAlcSeekBar.setProgress(temp_alc);

		Drawable tmpDrawable = null;
		Drawable tmpOnOffDrawable = null;
		if (mDataInfo.m_bMute == 0x01){
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
		}else{
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		}

		tv_mute.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

		int temp_bal=mDataInfo.m_bBal;
		int temp_fad=mDataInfo.m_bFad;
		if(mDataInfo.m_bBal==mDataInfo.m_bMinBalance) {
			temp_bal=0;
		}
		if(mDataInfo.m_bFad==mDataInfo.m_bMinBalance) {
			temp_fad=0;
		}
		if(mDataInfo.m_bBal>mDataInfo.m_bMaxBalance) {
			temp_bal=mDataInfo.m_bMaxBalance;
		}
		if(mDataInfo.m_bFad>mDataInfo.m_bMaxBalance) {
			temp_fad=mDataInfo.m_bMaxBalance;
		}
		mBalanceView.setBalanceLevelStatic(temp_bal,  temp_fad);
		if (mDataInfo.m_bSurroundSound == 0x01){
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
		}else{
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		}

		if (mDataInfo.m_bHaveSurroundSound) {
			tv_SurroundSound.setVisibility(View.VISIBLE);
			tv_SurroundSound.setOnClickListener(this);
		} else {
			tv_SurroundSound.setVisibility(View.GONE);
		}
		tv_SurroundSound.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);
		if(mDataInfo.title_sourround.length()>0)
		{
			tv_SurroundSound.setText(mDataInfo.title_sourround);
		}

		if(spAcoustic != null && spAcoustic.getSelectedItemPosition()!=mDataInfo.m_bAcoustic){
			spAcoustic.setSelection(mDataInfo.m_bAcoustic);
		}

		if(btnOtherSet != null){
			btnOtherSet.setText(mDataInfo.title_otherSetting);
		}

		if (mDataInfo.m_bOnOffTemp == 0x01){
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_on);
		}else{
			tmpDrawable = getResources().getDrawable(R.drawable.toggle_button_off);
		}

		if (mDataInfo.m_bHaveOnOffTemp) {
			tv_on_off_temp.setVisibility(View.VISIBLE);
			tv_on_off_temp.setOnClickListener(this);
		}
		else {
			tv_on_off_temp.setVisibility(View.GONE);
		}
		tv_on_off_temp.setCompoundDrawablesWithIntrinsicBounds(null, null , tmpDrawable, null);

		if(mDataInfo.title_onOffTemp.length()>0)
		{
			tv_on_off_temp.setText(mDataInfo.title_onOffTemp);
		}

		if(mDataInfo.title_tre.length()>0)
		{
			TextTRE.setText(mDataInfo.title_tre);
		}

		if(mDataInfo.title_mid.length()>0)
		{
			TextMid.setText(mDataInfo.title_mid);
		}

		if(mDataInfo.title_bass.length()>0)
		{
			TextBass.setText(mDataInfo.title_bass);
		}

		if(mDataInfo.title_boom.length()>0)
		{
			TextBoom.setText(mDataInfo.title_boom);
		}

		if(mDataInfo.title_ALC.length()>0)
		{
			textALC.setText(mDataInfo.title_ALC);
		}

		if (mDataInfo.m_bHaveSpeedOfLinkage) {
			btn_SpeedOfLinkageAdd.setOnClickListener(this);
			btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
			tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
			btn_SpeedOfLinkageSub.setOnClickListener(this);
			btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
			((TextView)findViewById(R.id.SpeedOfLinkage)).setVisibility(View.VISIBLE);
		}
		else {
			btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
			tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
			btn_SpeedOfLinkageSub.setVisibility(View.GONE);
			((TextView)findViewById(R.id.SpeedOfLinkage)).setVisibility(View.GONE);
		}
		if (tv_SpeedOfLinkageVlue != null) {
			tv_SpeedOfLinkageVlue.setText(mDataInfo.m_bSpeedOfLinkageRid);
		}
		if(tvOtherMessage != null){
			tvOtherMessage.setText(mDataInfo.m_bOtherMessage);
		}
	}


	@Override
	public void Refresh(int type, int canID) {
		if (CanBaseData.CanEQType==type){
			updateEQ();
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden){
			mBalanceView.monitorThreadStop();
		}else{
//            mBalanceView.monitorThreadStart();
			updateEQ();
		}
	}

	@Override
	public void onClick(View v) {
		Log.e(TAG, "v.id:"+v);
		if (mDataInfo != null) {
			mDataInfo.onClick(v);
		}
	}

	@Override
	public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
		if(mDataInfo != null){
			mDataInfo.onItemSelect(parent, view, position, id);
		}
	}

	@Override
	public void onNothingSelected(AdapterView<?> parent) {

	}
}
