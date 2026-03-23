package com.hcn.autocan.dogen.toyata;

import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class DogenCrownEQFragment extends BaseFragment implements OnClickListener{

    DogenToyataCrownCandata mCanbusData = null;
    
    private EqBalanceView mBalanceView=null;
    private VerticalSeekBar mTreSeekBar=null;
    private VerticalSeekBar mBassSeekBar=null;
    private VerticalSeekBar mVolSeekBar=null;
    private VerticalSeekBar mMidSeekBar=null;
    
    TextView mBass = null;
    TextView mTre = null;
    TextView mVol = null;
    TextView mMid = null;
    
    Button mBassAdd, mBassDec, mTreAdd, mTreDec, mVolAdd, mVolDec, mFadAdd, mFadDec, mBalAdd, mBalDec = null;
    Button mMidAdd, mMidDec;
    
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.dogen_crown_eq;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mBalanceView=findViewById(R.id.ToyotaBalance);
        mBalanceView.setmBalanceDepth(15);
//        mBalanceView.monitorThreadStart();

        mTreSeekBar=findViewById(R.id.dogen_skbar_tre);
        mTreSeekBar.setEnabled(false);
        mTreSeekBar.setMax(10);
        mBassSeekBar=findViewById(R.id.dogen_skbar_bas);
        mBassSeekBar.setEnabled(false);
        mBassSeekBar.setMax(10);
        mMidSeekBar=findViewById(R.id.dogen_skbar_mid);
        mMidSeekBar.setEnabled(false);
        mMidSeekBar.setMax(10);
        mVolSeekBar = findViewById(R.id.dogen_skbar_vol);
        mVolSeekBar.setEnabled(false);
        mVolSeekBar.setMax(63);
        
        mBass = findViewById(R.id.dogen_show_bas);
        mTre = findViewById(R.id.dogen_show_tre);
        mVol = findViewById(R.id.dogen_show_vol);
        mMid = findViewById(R.id.dogen_show_mid);
        
        mBassAdd = findViewById(R.id.dogen_add_bas);
        mBassAdd.setOnClickListener(this);
        mBassDec = findViewById(R.id.dogen_sub_bas);
        mBassDec.setOnClickListener(this);
        mTreAdd = findViewById(R.id.dogen_add_tre);
        mTreAdd.setOnClickListener(this);
        mTreDec = findViewById(R.id.dogen_sub_tre);
        mTreDec.setOnClickListener(this);
        mVolAdd = findViewById(R.id.dogen_add_vol);
        mVolAdd.setOnClickListener(this);
        mVolDec = findViewById(R.id.dogen_sub_vol);
        mVolDec.setOnClickListener(this);
        mMidAdd = findViewById(R.id.dogen_add_mid);
        mMidAdd.setOnClickListener(this);
        mMidDec = findViewById(R.id.dogen_sub_mid);
        mMidDec.setOnClickListener(this);
        
        mFadAdd = findViewById(R.id.dogen_fad_add);
        mFadAdd.setOnClickListener(this);
        mFadDec = findViewById(R.id.dogen_fad_dec);
        mFadDec.setOnClickListener(this);
        mBalAdd = findViewById(R.id.dogen_bal_add);
        mBalAdd.setOnClickListener(this);
        mBalDec = findViewById(R.id.dogen_bal_dec);
        mBalDec.setOnClickListener(this);
        

        if(mActivity.getCanService() != null){
            mCanbusData = (DogenToyataCrownCandata) mActivity.getCanService().getBaseDecorder().getCanbusData();
            mBalanceView.setBalanceLevelStatic(mCanbusData.mBAL, mCanbusData.mFAD);
            updateEQ();
        }
        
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
            mTreSeekBar.setProgress(mCanbusData.mTRE);
            mVolSeekBar.setProgress(mCanbusData.mVOL);
            mBassSeekBar.setProgress(mCanbusData.mBASS);
            mBalanceView.setBalanceLevelStatic( mCanbusData.mBAL,  mCanbusData.mFAD);
            
            if(mBass != null){
                mBass.setText((mCanbusData.mBASS-5)+"");
            }
            if(mTre != null){
                mTre.setText((mCanbusData.mTRE -5) + "");
            }
            if(mMid != null){
                mMid.setText((mCanbusData.mMID-5) +"");
            }
            if(mVol != null){
                mVol.setText(mCanbusData.mVOL +"");
            }
            
            
        }
    }

    @Override
    public void onClick(View button) {
        // TODO Auto-generated method stub
        byte[] data = new byte[4];
        data[0] = (byte) 0x84;
        data[1] = (byte) 0x02;
        switch(button.getId()){
            case R.id.dogen_add_bas:
                data[2] = (byte) 0x0C;
                data[3] = (byte) 0x01;
                break;
            case R.id.dogen_add_tre:
                data[2] = (byte) 0x0D;
                data[3] = (byte) 0x01;
                break;
            case R.id.dogen_add_vol:
                data[2] = (byte) 0x07;
                if(mCanbusData.mVOL <63)
                    data[3] = (byte) (mCanbusData.mVOL+1);
                else
                    data[3] = (byte) 63;
                break;
            case R.id.dogen_sub_bas:
                data[2] = (byte) 0x0C;
                data[3] = (byte) 0x02;
                break;
            case R.id.dogen_sub_tre:
                data[2] = (byte) 0x0D;
                data[3] = (byte) 0x02;
                break;
            case R.id.dogen_sub_vol:
                data[2] = (byte) 0x07;
                if(mCanbusData.mVOL >0)
                    data[3] = (byte) (mCanbusData.mVOL-1);
                else
                    data[3] = (byte) 0x00;
                break;
            case R.id.dogen_fad_add:
                data[2] = (byte) 0x0E;
                data[3] = (byte) 0x01;
                break;
            case R.id.dogen_fad_dec:
                data[2] = (byte) 0x0E;
                data[3] = (byte) 0x02;
                break;
            case R.id.dogen_bal_add:
                data[2] = (byte) 0x0F;
                data[3] = (byte) 0x01;
                break;
            case R.id.dogen_bal_dec:
                data[2] = (byte) 0x0F;
                data[3] = (byte) 0x02;
                break;
            case R.id.dogen_add_mid:
                data[2] = (byte) 0x10;
                data[3] = (byte) 0x01;
                break;
            case R.id.dogen_sub_mid:
                data[2] = (byte) 0x10;
                data[3] = (byte) 0x02;
                break;
            default:
                data[2] = (byte) 0x00;
                data[3] = (byte) 0x00;
                break;
        }
        mActivity.getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
    }
    
    
}
