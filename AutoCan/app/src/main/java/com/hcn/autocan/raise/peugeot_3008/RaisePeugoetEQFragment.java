package com.hcn.autocan.raise.peugeot_3008;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class RaisePeugoetEQFragment extends BaseFragment implements OnClickListener{

    int mBASS = 0x00;
    int mTRE = 0x00;
    int mFr = 0x00;
    int mLe = 0x00;
    int mBeep = 0;
    int mAutoVolume=0;
    int mDistribution=0;

    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private VerticalSeekBar mFrRiSeekBar =null;
    private VerticalSeekBar mLeRiSeekBar =null;
    
    TextView mBass = null;
    TextView mTre = null;
    TextView mFrRi = null;
    TextView mLeRi = null;

    TextView beep = null;
    TextView autoVolume = null;
    TextView showAutoVolume=null;
    TextView distribution = null;
    TextView showDistibution = null;
    
    Button mBassAdd, mBassDec, mTreAdd, mTreDec, mFrAdd, mFrDec, mLeAdd, mLeDec = null;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.peugeot_eq_frag;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mTreSeekBar=findViewById(R.id.dogen_skbar_tre);
        mTreSeekBar.setEnabled(false);
        mBassSeekBar=findViewById(R.id.dogen_skbar_bas);
        mBassSeekBar.setEnabled(false);
        mFrRiSeekBar = findViewById(R.id.seekbar_fr_ri);
        mFrRiSeekBar.setEnabled(false);
        mLeRiSeekBar = findViewById(R.id.seekbar_le_ri);
        mLeRiSeekBar.setEnabled(false);
        if(isRZC()){
            mTreSeekBar.setMax(18);
            mBassSeekBar.setMax(18);
            mFrRiSeekBar.setMax(18);
            mLeRiSeekBar.setMax(18);
        }else {
            mTreSeekBar.setMax(14);
            mBassSeekBar.setMax(14);
            mFrRiSeekBar.setMax(14);
            mLeRiSeekBar.setMax(14);
        }
        
        mBass = findViewById(R.id.dogen_show_bas);
        mTre = findViewById(R.id.dogen_show_tre);
        mFrRi = findViewById(R.id.show_fr_ri);
        mLeRi = findViewById(R.id.show_le_ri);
        ((TextView)findViewById(R.id.text_show_fr_ri)).setText("Fr-Ri");
        ((TextView)findViewById(R.id.text_show_le_ri)).setText("Le-Ri");
        
        mBassAdd = findViewById(R.id.dogen_add_bas);
        mBassAdd.setOnClickListener(this);
        mBassDec = findViewById(R.id.dogen_sub_bas);
        mBassDec.setOnClickListener(this);
        mTreAdd = findViewById(R.id.dogen_add_tre);
        mTreAdd.setOnClickListener(this);
        mTreDec = findViewById(R.id.dogen_sub_tre);
        mTreDec.setOnClickListener(this);
        mFrAdd = findViewById(R.id.add_fr_ri);
        mFrAdd.setOnClickListener(this);
        mFrDec = findViewById(R.id.sub_fr_ri);
        mFrDec.setOnClickListener(this);
        mLeAdd = findViewById(R.id.add_le_ri);
        mLeAdd.setOnClickListener(this);
        mLeDec = findViewById(R.id.sub_le_ri);
        mLeDec.setOnClickListener(this);
        //
        beep = findViewById(R.id.beep);
        beep.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mBeep == 0){
                    mBeep = 1;
                    beep.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_on), null);
                    byte[] data = new byte[4];
                    data[0] = 0x05;
                    data[1] = 0x09;
                    data[2] = 0x14;
                    data[3] = (byte) mBeep;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }else{
                    mBeep = 0;
                    beep.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_off), null);
                    byte[] data = new byte[4];
                    data[0] = 0x05;
                    data[1] = 0x09;
                    data[2] = 0x14;
                    data[3] = (byte) mBeep;
                    mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        //
        autoVolume = findViewById(R.id.auto_volume);
        showAutoVolume=findViewById(R.id.auto_volume_value);
        autoVolume.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mAutoVolume==0){
                    mAutoVolume=1;
                    autoVolume.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_on), null);
                    showAutoVolume.setText(getString(R.string.activad));
                }else{
                    mAutoVolume=0;
                    autoVolume.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_off), null);
                    showAutoVolume.setText(getString(R.string.deactivated));
                }
                sendEqCmd();
            }
        });
        //
        distribution = findViewById(R.id.distribution);
        showDistibution=findViewById(R.id.distribution_value);
        distribution.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mDistribution==0){
                    mDistribution=1;
                    distribution.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_on), null);
                    showDistibution.setText(getString(R.string.eq_all_passengers));
                }else{
                    mDistribution=0;
                    distribution.setCompoundDrawablesWithIntrinsicBounds(null, null , getResources().getDrawable(R.drawable.toggle_button_off), null);
                    showDistibution.setText(getString(R.string.eq_driver));
                }
                sendEqCmd();
            }
        });
        updateEQ();
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanEQType==type){
            updateEQ();
        }
    }

    private void updateEQ(){
        if (mActivity.getCanService()!=null) {
            mTreSeekBar.setProgress(mTRE);
            mFrRiSeekBar.setProgress(mFr);
            mLeRiSeekBar.setProgress(mLe);
            mBassSeekBar.setProgress(mBASS);

            if( isRZC() ){
                if(mBass != null){
                    mBass.setText((mBASS - 9)+"");
                }
                if(mTre != null){
                    mTre.setText((mTRE - 9) + "");
                }
                if(mFrRi != null){
                    mFrRi.setText((mFr - 9) +"");
                }
                if(mLeRi != null){
                    mLeRi.setText((mLe - 9) +"");
                }
            }else {
                if(mBass != null){
                    mBass.setText((mBASS-7)+"");
                }
                if(mTre != null){
                    mTre.setText((mTRE -7) + "");
                }
                if(mFrRi != null){
                    mFrRi.setText((mFr -7) +"");
                }
                if(mLeRi != null){
                    mLeRi.setText((mLe -7) +"");
                }
            }
        }
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        switch(button.getId()){
            case R.id.dogen_add_bas:
                if(isRZC()){
                    if(mBASS < 18)
                        mBASS++;
                }else {
                    if(mBASS < 14)
                        mBASS++;
                }
                break;
            case R.id.dogen_add_tre:
                if( isRZC() ){
                    if (mTRE < 18)
                        mTRE++;
                }else {
                    if (mTRE < 14)
                        mTRE++;
                }
                break;
            case R.id.add_fr_ri:
                if( isRZC() ){
                    if(mFr < 18)
                        mFr++;
                }else {
                    if(mFr < 14)
                        mFr++;
                }
                break;
            case R.id.add_le_ri:
                if( isRZC() ){
                    if(mLe < 18)
                        mLe++;
                }else {
                    if(mLe < 14)
                        mLe++;
                }
                break;
            case R.id.dogen_sub_bas:
                if(mBASS > 0)
                    mBASS--;
                break;
            case R.id.dogen_sub_tre:
                if(mTRE > 0)
                    mTRE--;
                break;
            case R.id.sub_fr_ri:
                if(mFr > 0)
                    mFr--;
                break;
            case R.id.sub_le_ri:
                if(mLe > 0)
                    mLe--;
                break;
             default:
                break;
        }
        sendEqCmd();
        updateEQ();
    }

    private void sendEqCmd(){
        byte[] data = new byte[8];
        data[0] = (byte) 0x09;
        data[1] = (byte) 0x09;
        data[2] = (byte) 0x13;
        data[3] = (byte) mBASS;
        data[4] = (byte) mFr;
        data[5] = (byte) mLe;
        data[6] = (byte) mTRE;
        data[7] = (byte) (128*mAutoVolume + 64*mDistribution);
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }

    private boolean isRZC(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_H){
            return true;
        }
        return false;
    }
}
