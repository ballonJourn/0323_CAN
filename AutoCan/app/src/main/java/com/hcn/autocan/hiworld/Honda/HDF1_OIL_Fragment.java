package com.hcn.autocan.hiworld.Honda;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HDF1_OIL_Fragment extends BaseFragment implements
        OnClickListener {
    private CanbusData_HDF1 cHONDA = null;
    private ProgressBar[] CurPageprogressBar = new ProgressBar[3];
    private ProgressBar[] TripAPageprogressBar = new ProgressBar[4];
    private LinearLayout mTabLayout = null;
    private TextView mTvClear = null;// 清除油耗记录

    private byte mCurrentPage = 1;// 1:当前油耗页 2:历史油耗页

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.hdf1_oil_layout_gn;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        cHONDA = (CanbusData_HDF1) mActivity.getCanService().getBaseDecorder().getCanbusData();
        CurPageprogressBar[0] = findViewById(R.id.CurrentOilprogressBar);
        CurPageprogressBar[0].setMax(21);
        CurPageprogressBar[1] = findViewById(R.id.AvergaeOilprogressBar1);
        CurPageprogressBar[2] = findViewById(R.id.AvergaeOilprogressBar2);

        TripAPageprogressBar[0] = findViewById(R.id.TripAprogressBar);
        TripAPageprogressBar[1] = findViewById(R.id.HistoryprogressBar1);
        TripAPageprogressBar[2] = findViewById(R.id.HistoryprogressBar2);
        TripAPageprogressBar[3] = findViewById(R.id.HistoryprogressBar3);

//        mTabLayout = findViewById(R.id.tablayout);

        TextView ivCurrentPage = findViewById(R.id.tab1);
        ivCurrentPage.setOnClickListener(this);
        TextView ivTripAPage = findViewById(R.id.tab2);
        ivTripAPage.setOnClickListener(this);
//        mTvClear = findViewById(R.id.clear);
//        mTvClear.setOnClickListener(this);
        // 初始化刻度值
//        SetViewTextByID(R.id.CurrentPageScaleLabel0, "0");
//        SetViewTextByID(R.id.CurrentPageScaleLabel10, "10");
//        SetViewTextByID(R.id.CurrentPageScaleLabel20, "20");

//        SetViewTextByID(R.id.ScaleLabel0, "0");
//        SetViewTextByID(R.id.ScaleLabel10, "10");
//        SetViewTextByID(R.id.ScaleLabel20, "20");
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        ShowPage();
    }

    protected void SetViewTextByID(int id, String textsource) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(textsource);
        }
    }

    public void UpdatePage() {
            CurPageprogressBar[0].setProgress(cHONDA.m_CurrentCousum);

            if (cHONDA.m_CurrentCousum == -1) {
                SetViewTextByID(R.id.CurrentOil, "----");
            } else if (cHONDA.m_CurrentOilUnit == 0x00) {// mpg
                SetViewTextByID(R.id.CurrentOil, String.format("%d%s",
                        cHONDA.m_CurrentCousum, getString(R.string.honda_mpg)));
            } else if (cHONDA.m_CurrentOilUnit == 0x01) {// km/l
                SetViewTextByID(R.id.CurrentOil, String.format("%d%s",
                        cHONDA.m_CurrentCousum, getString(R.string.kmL)));
            } else if (cHONDA.m_CurrentOilUnit == 0x02) {// L/100LM
                SetViewTextByID(R.id.CurrentOil,
                        String.format("%d%s", cHONDA.m_CurrentCousum,
                                getString(R.string.hundredMile)));
            }
            
            CurPageprogressBar[1].setMax(cHONDA.m_CurrentOilRange);
            CurPageprogressBar[1].setProgress((int) (cHONDA.m_CurAverageOil));

            CurPageprogressBar[2].setMax(cHONDA.m_CurrentOilRange);
            CurPageprogressBar[2]
                    .setProgress((int) (cHONDA.m_LastTimeAverageOil));

            if (cHONDA.m_CurAverageOil == -1) {
                SetViewTextByID(R.id.AverageOilValue1, "----");
            } else if (cHONDA.m_HistoryOilUnit == 0x00) {// mpg
                SetViewTextByID(R.id.AverageOilValue1, String.format("%.1f%s",
                        cHONDA.m_CurAverageOil, getString(R.string.honda_mpg)));
            } else if (cHONDA.m_HistoryOilUnit == 0x01) {// km/l
                SetViewTextByID(R.id.AverageOilValue1, String.format("%.1f%s",
                        cHONDA.m_CurAverageOil, getString(R.string.kmL)));
            } else if (cHONDA.m_HistoryOilUnit == 0x02) {// L/100LM
                SetViewTextByID(R.id.AverageOilValue1,
                        String.format("%.1f%s", cHONDA.m_CurAverageOil,
                                getString(R.string.hundredMile)));
            }

            if (cHONDA.m_LastTimeAverageOil == -1) {
                SetViewTextByID(R.id.AverageOilValue2, "----");
            } else if (cHONDA.m_HistoryOilUnit == 0x00) {// mpg
                SetViewTextByID(R.id.AverageOilValue2, String.format("%.1f%s",
                        cHONDA.m_LastTimeAverageOil,
                        getString(R.string.honda_mpg)));
            } else if (cHONDA.m_HistoryOilUnit == 0x01) {// km/l
                SetViewTextByID(R.id.AverageOilValue2, String.format("%.1f%s",
                        cHONDA.m_LastTimeAverageOil, getString(R.string.kmL)));
            } else if (cHONDA.m_HistoryOilUnit == 0x02) {// L/100LM
                SetViewTextByID(R.id.AverageOilValue2, String.format("%.1f%s",
                        cHONDA.m_LastTimeAverageOil,
                        getString(R.string.hundredMile)));
            }
            if (cHONDA.mTrip_A == -1) {
                SetViewTextByID(R.id.TripADistance, "----");
            } else if (cHONDA.m_TripAUnit == 0x00) {
                SetViewTextByID(R.id.TripADistance, String.format("%.1f%s",
                        cHONDA.mTrip_A, getString(R.string.km)));
            } else {
                SetViewTextByID(R.id.TripADistance, String.format("%.1f%s",
                        cHONDA.mTrip_A, getString(R.string.mile)));
            }

            TripAPageprogressBar[0].setMax(cHONDA.m_CurrentOilRange);
            TripAPageprogressBar[0].setProgress((int) (cHONDA.m_avrageoil));

            if (cHONDA.m_avrageoil == -1) {
                SetViewTextByID(R.id.TripAOil, "----");
            } else if (cHONDA.m_AverageOilUnit == 0x00) {// mpg
                SetViewTextByID(R.id.TripAOil, String.format("%.1f%s",
                        cHONDA.m_avrageoil, getString(R.string.honda_mpg)));
            } else if (cHONDA.m_AverageOilUnit == 0x01) {// km/l
                SetViewTextByID(R.id.TripAOil, String.format("%.1f%s",
                        cHONDA.m_avrageoil, getString(R.string.kmL)));
            } else if (cHONDA.m_AverageOilUnit == 0x02) {// L/100LM
                SetViewTextByID(R.id.TripAOil, String.format("%.1f%s",
                        cHONDA.m_avrageoil, getString(R.string.hundredMile)));
            }

            if (cHONDA.m_TripAUnit == 0x00) {
                if (cHONDA.mHistoryDistance1 == -1) {
                    SetViewTextByID(R.id.HistoryDistance1, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance1, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance1,
                            getString(R.string.km)));
                }
                if (cHONDA.mHistoryDistance2 == -1) {
                    SetViewTextByID(R.id.HistoryDistance2, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance2, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance2,
                            getString(R.string.km)));
                }
                if (cHONDA.mHistoryDistance3 == -1) {
                    SetViewTextByID(R.id.HistoryDistance3, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance3, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance3,
                            getString(R.string.km)));
                }
            } else {
                if (cHONDA.mHistoryDistance1 == -1) {
                    SetViewTextByID(R.id.HistoryDistance1, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance1, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance1,
                            getString(R.string.mile)));
                }
                if (cHONDA.mHistoryDistance2 == -1) {
                    SetViewTextByID(R.id.HistoryDistance2, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance2, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance2,
                            getString(R.string.mile)));
                }
                if (cHONDA.mHistoryDistance3 == -1) {
                    SetViewTextByID(R.id.HistoryDistance3, "----");
                } else {
                    SetViewTextByID(R.id.HistoryDistance3, String.format(
                            "%.1f%s", cHONDA.mHistoryDistance3,
                            getString(R.string.mile)));
                }
            }

            TripAPageprogressBar[1].setMax(cHONDA.m_CurrentOilRange);//m_HistoryOilRange
            TripAPageprogressBar[1].setProgress((int) (cHONDA.m_fHistoryOil1));

            TripAPageprogressBar[2].setMax(cHONDA.m_CurrentOilRange);
            TripAPageprogressBar[2].setProgress((int) (cHONDA.m_fHistoryOil2));

            TripAPageprogressBar[3].setMax(cHONDA.m_CurrentOilRange);
            TripAPageprogressBar[3].setProgress((int) (cHONDA.m_fHistoryOil3));

            if (cHONDA.m_HistoryOilUnit == 0x00) {// mpg
                if (cHONDA.m_fHistoryOil1 == -1) {
                    SetViewTextByID(R.id.HistoryOil1, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil1, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil1,
                            getString(R.string.honda_mpg)));
                }
                if (cHONDA.m_fHistoryOil2 == -1) {
                    SetViewTextByID(R.id.HistoryOil2, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil2, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil2,
                            getString(R.string.honda_mpg)));
                }
                if (cHONDA.m_fHistoryOil3 == -1) {
                    SetViewTextByID(R.id.HistoryOil3, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil3, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil3,
                            getString(R.string.honda_mpg)));
                }
            } else if (cHONDA.m_HistoryOilUnit == 0x01) {// km/l
                if (cHONDA.m_fHistoryOil1 == -1) {
                    SetViewTextByID(R.id.HistoryOil1, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil1, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil1, getString(R.string.kmL)));
                }
                if (cHONDA.m_fHistoryOil2 == -1) {
                    SetViewTextByID(R.id.HistoryOil2, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil2, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil2, getString(R.string.kmL)));
                }
                if (cHONDA.m_fHistoryOil3 == -1) {
                    SetViewTextByID(R.id.HistoryOil3, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil3, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil3, getString(R.string.kmL)));
                }
            } else if (cHONDA.m_HistoryOilUnit == 0x02) {// L/100LM
                if (cHONDA.m_fHistoryOil1 == -1) {
                    SetViewTextByID(R.id.HistoryOil1, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil1, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil1,
                            getString(R.string.hundredMile)));
                }
                if (cHONDA.m_fHistoryOil2 == -1) {
                    SetViewTextByID(R.id.HistoryOil2, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil2, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil2,
                            getString(R.string.hundredMile)));
                }
                if (cHONDA.m_fHistoryOil3 == -1) {
                    SetViewTextByID(R.id.HistoryOil3, "----");
                } else {
                    SetViewTextByID(R.id.HistoryOil3, String.format("%.1f%s",
                            cHONDA.m_fHistoryOil3,
                            getString(R.string.hundredMile)));
                }
            }
        if (cHONDA.m_fAvailableMileage == -1) {
            SetViewTextByID(R.id.CanDriveDistanceValue, "----");
        } else if (cHONDA.m_MileageUnit == 0x00) {
            SetViewTextByID(R.id.CanDriveDistanceValue, String.format("%d%s",
                    cHONDA.m_fAvailableMileage, getString(R.string.km)));
        } else {
            SetViewTextByID(R.id.CanDriveDistanceValue, String.format("%d%s",
                    cHONDA.m_fAvailableMileage, getString(R.string.mile)));
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            UpdatePage();
        }
    }

    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub
        if (CanBaseData.CanOilType == type) {
            UpdatePage();
        }
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        switch (v.getId()) {
        case R.id.tab1:
            if (mCurrentPage != 1) {
                mCurrentPage = 1;
                ShowPage();
            }

            break;
        case R.id.tab2:
            if (mCurrentPage != 2) {
                mCurrentPage = 2;
                ShowPage();
            }
            break;
        case R.id.clear:
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle(R.string.Peugeot_HundredOil);
            builder.setMessage(R.string.honda_ClearWarning);
            builder.setPositiveButton(R.string.OK,
                    new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // // TODO Auto-generated method stub
                            if (mActivity.getCanService() != null) {
                                byte[] data = new byte[4];
                                data[0] = (byte) 0x90;
                                data[1] = (byte) 0x02;
                                data[2] = (byte) 0x33;
                                data[3] = (byte) 0x03;
                                mActivity.getCanService().getBaseDecorder()
                                        .sendCmdToCan(data, data.length);
                            }
                        }
                    });

            builder.setNegativeButton(R.string.Cancel,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });
            builder.show();
            break;
        default:
            break;
        }
    }

    public void ShowPage() {
        RelativeLayout mCurrentPageLayout = findViewById(R.id.CurrentPagelayout);
        RelativeLayout mTripAPageLayout = findViewById(R.id.TripAlayout);
        UpdatePage();
        if (mCurrentPage == 0x01) {
//            mTabLayout.setBackgroundResource(R.drawable.civic_oil_tab1);
            mCurrentPageLayout.setVisibility(View.VISIBLE);
            mTripAPageLayout.setVisibility(View.GONE);
//            mTvClear.setVisibility(View.GONE);
        } else if (mCurrentPage == 0x02) {
//            mTabLayout.setBackgroundResource(R.drawable.civic_oil_tab2);
            mCurrentPageLayout.setVisibility(View.GONE);
            mTripAPageLayout.setVisibility(View.VISIBLE);
//            mTvClear.setVisibility(View.VISIBLE);
        }
    }
}

