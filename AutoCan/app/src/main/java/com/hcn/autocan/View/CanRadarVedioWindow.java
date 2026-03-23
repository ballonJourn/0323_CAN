package com.hcn.autocan.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

import android.Configures.HConfig;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.PorterDuff.Mode;
import android.os.Build;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.WindowManager.LayoutParams;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.hcn.autocan.XBS.Honda.XBSHondaYage9_20Decoder;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9_24Decoder;
import com.hcn.autocan.avm.AvmContants;
import com.hcn.autocan.bnr.hyundai.Sonata8DataDecoder;
import com.hcn.autocan.hiworld.Chery.HW_CanData_Chery;
import com.hcn.autocan.hiworld.Honda.*;
import com.hcn.autocan.hiworld.besturn.CanbusData_17X80;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.autocan.hiworld.baic.CanbusData_Baic;
import com.hcn.autocan.oudi.landwind.Landwind_DataDecorder;
import com.hcn.autocan.oudi.baic.BAIC_DataDecorder;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;

/**
 * 显示倒车雷达
 */
public class CanRadarVedioWindow extends CanWindowBase implements View.OnClickListener {
    private static final String TAG = "RadarVedioWindow";
    public static final String ACTION_SHOW_CAMERA_SET = "com.hcn.ACTION_SHOW_CAMERA_SET";
    CanDataBaseDecorder mDataDecorder = null;
    private boolean mIsVedioSet = false;
    SharedPreferencesUtil sp = null;

    public int mFrontLeft = 8;
    public int mFrontRight = 8;
    public int mFrontMidLeft = 8;
    public int mFrontMidRight = 8;
    public int mFrontLeftWide = 8;
    public int mFrontRightWide = 8;
    public int mFrontLeftMidWide = 8;
    public int mFrontRightMidWide = 8;
    public int mRearLeft = 8;
    public int mRearRight = 8;
    public int mRearMidLeft = 8;
    public int mRearMidRight = 8;
    public int mRearLeftWide = 8;
    public int mRearRightWide = 8;
    public int mRearLeftMidWide = 8;
    public int mRearRightMidWide = 8;

    public int mFrontLeft_backup = 8;
    public int mFrontRight_backup = 8;
    public int mFrontMidLeft_backup = 8;
    public int mFrontMidRight_backup = 8;

    public int mRearLeft_backup = 8;
    public int mRearRight_backup = 8;
    public int mRearMidLeft_backup = 8;
    public int mRearMidRight_backup = 8;

    RelativeLayout mRadarRightShowLayout = null;// 右侧雷达显示状态
    RelativeLayout mRadarRightHideLayout = null;// 右侧雷达隐藏状态
    LinearLayout mHonda360VedioMode = null;
    LinearLayout mA360CameraMode = null;
    public boolean misRardar_16 = false; //  是否带16雷达标志

    public boolean mRadarMuteHave = false; // 是否有雷达静音选项
    public boolean mParkModeHave = false; // 是否有驻车模式选项（标准和沿路边）
    ImageButton mBtnHideRightRadar;
    ImageButton mBtnShowRightRadar;

    //KIA 360 menu,add by lwl
    private ArrayList<Button> kiaButtons;

    // 大众通用
    public int mRadarMute = 0; // 雷达静音状态
    public int mParkMode = 0; // 驻车模式状态
    ImageButton mRadarMuteBtn = null;
    ImageButton mParkModeBtn = null;
    // 本田
    ImageView mHondaVideoNormal = null;// 正常
    ImageView mHondaVideoOverlook = null;// 俯角
    ImageView mHondaVideoWide = null;// 广角
    ImageView mHondaVideoAllWide = null;// 全广角
    // 奔腾
    ImageView mA360Front = null;
    ImageView mA360Rear = null;
    ImageView mA360Left = null;
    ImageView mA360Right = null;
    ImageView mA360Home = null;

    // 丰田16款RAV4和普拉多全景
    Button mBtn_RAV4_AVM_Left_Bottom = null;
    Button mBtn_RAV4_AVM_Mid_Bottom = null;
    Button mBtn_RAV4_AVM_Right_Bottom = null;

    Button mBtn_RAV4_AVM_Left_Top = null;
    Button mBtn_RAV4_AVM_Mid_Top = null;
    Button mBtn_RAV4_AVM_Right_Top = null;

    public int mRadarParkSwitch = 0; // 驻车辅助开关

    /*** 17款迈腾 ****/
    public int mHaveOrginalCarCamera = 0;// 大众是否带有原车后摄像头
    public int mBrightness = 0x1E;// 亮度
    public int mChroma = 0x1E;// 色度
    public int mContrastRatio = 0x1E;// 对比度
    // public boolean isExit = false;
    public boolean firstpark = true;
    private boolean mCanSwitch = true;// 是否可隐藏雷达
    int mChangLayout = 1;//竖直雷达
    boolean mChangFirst = true;

    View radarview_layout_frame = null;

    View videotone_dz_btn_layout = null;
    View videotone_dz_pro_layout = null;
    View videotone_dz_layout = null;
    ImageButton camera_return = null;
    ImageButton camera_brightness = null;
    ImageButton camera_chroma = null;
    ImageButton camera_contrast_ratio = null;

    View videoview_dz_layout = null;

    ImageButton camera_exit = null;
    ImageButton camera_standard = null;
    ImageButton camera_border = null;
    ImageButton camera_elevation = null;
    ImageButton camera_wide_angle = null;
    ImageButton camera_tone = null;

    SeekBar seekBar_brightness = null;
    SeekBar seekBar_chroma = null;
    SeekBar seekBar_contrast_ratio = null;

    public int camera_showpageId = 0;
    /*** 12款福克斯 ****/
    private RelativeLayout mFordActiveParkLayout = null;
    private ImageView mLeftImage = null;
    private ImageView mRightImage = null;
    private TextView mMainTextView = null;
    private TextView mMsgBoxTextView = null;
    // //*****************************************////
    public SurfaceHolder holder;
    public MyView mmyView;

    int m_nM;
    int m_nN;
    int m_nMaxAngle;
    float m_fU;
    float m_fV;
    float m_ff;

    int m_nScrWidth;
    int m_nScrHeight;

    float m_fD;
    float m_fd;
    float m_fH;
    int m_nSeta;
    float m_fSeta;

    float m_fL;
    float m_fW;

    float m_fAlpha;
    float m_arcAlpha;
    int m_nl;

    float m_paraml;
    float m_paramk;

    float m_fBGY;
    int m_nSamples;
    ArrayList<HCFPoint> m_vecfBGInboard = new ArrayList<HCFPoint>();
    ArrayList<HCFPoint> m_vecfBGOutboard = new ArrayList<HCFPoint>();
    ArrayList<Point> m_vecnScrInboard = new ArrayList<Point>();
    ArrayList<Point> m_vecnScrOutboard = new ArrayList<Point>();

    ArrayList<HCFPoint> m_vecfBGLeft = new ArrayList<HCFPoint>();
    ArrayList<HCFPoint> m_vecfBGRight = new ArrayList<HCFPoint>();
    ArrayList<Point> m_vecnScrLeft = new ArrayList<Point>();
    ArrayList<Point> m_vecnScrRight = new ArrayList<Point>();

    HCColor g_colorArray[] = {(new HCColor(255, 0, 0)),
            (new HCColor(255, 255, 0)), (new HCColor(0, 0, 255)),
            (new HCColor(0, 0, 255)), (new HCColor(0, 0, 255)),
            (new HCColor(0XFF, 0XA5, 00))};
    EArithmetic m_arithmetic;

    int m_carType;

    float m_bgY1;
    float m_nSrcy1;
    float m_bgY2;
    float m_nSrcy2;
    float m_bgY3;
    float m_srcy3;

    class HCColor {
        int r;
        int g;
        int b;

        public HCColor(int mr, int mg, int mb) {
            // // TODO Auto-generated constructor stub
            this.r = mr;
            this.g = mg;
            this.b = mb;
        }

        public void SetRGB(int mr, int mg, int mb) {
            this.r = mr;
            this.g = mg;
            this.b = mb;
        }
    }

    class HCFPoint {
        float x;
        float y;

        public HCFPoint(float mx, float my) {
            // // TODO Auto-generated constructor stub
            this.x = mx;
            this.y = my;
        }
    }

    enum EArithmetic {
        eArithmetic1, // //需要测量视角/中心线与垂直方向夹角/摄像头安装高度
        eArithmetic2, // //需要三个点的y轴映射关系（y1, Y1_S) （y2, Y2_S) （y3, Y3_S)
        eArithmetic3, // //需要两个点的y轴映射关系（y1, Y1_S) (y2, Y2_S) 摄像头安装高度
    }

    enum EPTType {
        eLeftBoard, eRightBoard, eInBoard, eOutBoard,
    }

    class CamaraInfo {
        float m_nSrcy1;
        float m_nSrcy2;
        float m_nSrcy3;

        public CamaraInfo(float Y1, float Y2, float Y3) {
            // // TODO Auto-generated constructor stub
            this.m_nSrcy1 = Y1;
            this.m_nSrcy2 = Y2;
            this.m_nSrcy3 = Y3;
        }
    }

    class SCarInfo {
        int m_L; // //前后轮轴距
        int m_W; // //后轮轴长
        int m_d; // //像头安装位置偏离车尾中间向右侧的距离
        int m_D; // //后轮距离车尾的距离

        public SCarInfo(int L, int W, int d, int D) {
            // // TODO Auto-generated constructor stub
            this.m_L = L;
            this.m_W = W;
            this.m_d = d;
            this.m_D = D;
        }
    }

    static Boolean bdraw = false;
    HCColor g_color = new HCColor(0, 0, 0);
    static int g_nextx = 0;
    static int g_nexty = 0;
    static int g_x = 0;
    static int g_y = 0;
    static Iterator<Point> s_nextIt;
    double PI = 3.1415926535898;
    private SurfaceView vedioview = null;

    View Layout = null;
    Canvas c = null;
    public int angle = 0;
    public int direction = 0;
    private MyThread myThread;
    Paint p;
    private static CanRadarVedioWindow gInst;
    private Boolean ishaveDynamic = false;
    private Boolean ishavestatic = false;
    // //*************************ÿ������Ҫ�޸ĵĲ���****************************////
    // //car body info
    SCarInfo volkswagen_info = new SCarInfo(2700, 1807, 0, 1000);

    // //camarea info
    CamaraInfo Camara_volkswagen = new CamaraInfo(317, 255, 222);

    SCarInfo[] g_sCarInfo = {volkswagen_info};
    CamaraInfo[] g_CamaraInfo = {Camara_volkswagen};
    HCFPoint[][] m_sArrayPT = {{(new HCFPoint(0, 0x0)),
            (new HCFPoint(1, 0x1)), (new HCFPoint(2, 0x2)),
            (new HCFPoint(3, 0x03)), (new HCFPoint(4, 0x04)),
            (new HCFPoint(5, 0x05)), (new HCFPoint(6, 0x06)),
            (new HCFPoint(7, 0x7)), (new HCFPoint(8, 0x08)),
            (new HCFPoint(9, 0x9)), (new HCFPoint(10, 10)),
            (new HCFPoint(11, 11)), (new HCFPoint(12, 12)),
            (new HCFPoint(13, 13)), (new HCFPoint(14, 14)),
            (new HCFPoint(15, 15)), (new HCFPoint(16, 16)),
            (new HCFPoint(17, 17)), (new HCFPoint(18, 18)),
            (new HCFPoint(19, 19)), (new HCFPoint(20, 20)),
            (new HCFPoint(21, 21)), (new HCFPoint(22, 22)),
            (new HCFPoint(22, 23)), (new HCFPoint(23, 24)),
            (new HCFPoint(23, 25)), (new HCFPoint(24, 26)),
            (new HCFPoint(24, 27)), (new HCFPoint(25, 28)),
            (new HCFPoint(25, 29)), (new HCFPoint(26, 30)),
            (new HCFPoint(26, 31)), (new HCFPoint(27, 32)),
            (new HCFPoint(27, 33)), (new HCFPoint(28, 34)),
            (new HCFPoint(28, 35)), (new HCFPoint(29, 36)),
            (new HCFPoint(29, 37)), (new HCFPoint(30, 38)),
            (new HCFPoint(30, 39)), (new HCFPoint(31, 40)),
            (new HCFPoint(31, 41)), (new HCFPoint(32, 42)),
            (new HCFPoint(32, 43)), (new HCFPoint(33, 44)),
            (new HCFPoint(33, 45)), (new HCFPoint(34, 46)),
            (new HCFPoint(34, 47)), (new HCFPoint(35, 48)),
            (new HCFPoint(35, 49)), (new HCFPoint(36, 50)),
            (new HCFPoint(36, 51)), (new HCFPoint(37, 52)),
            (new HCFPoint(37, 53)), (new HCFPoint(38, 54))}};

    public CanRadarVedioWindow(int resource, CanDataBaseDecorder dataDecorder) {
        super();
        /*
         * 打开动态倒车轨迹需要步骤： 1 设置 ishaveDynamic=true; 2 设置 carnumber（g_sCarInfo中的下标）
         * 3 设置 g_sCarInfo 车辆尺寸信息 4 设置 g_CamaraInfo
         * 摄像头安装参数（见MTK3360平台的BackCarCurve.ini文件） 5 设置 m_sArrayPT 车辆转角点阵数据
         */
        int carnumber = 0;
        ishaveDynamic = true;

        gInst = this;
        mDataDecorder = dataDecorder;
        sp = new SharedPreferencesUtil(mDataDecorder.mServiceContext);
        if (Build.VERSION.SDK_INT >= 26) {//8.0新特性
            SetLayout(resource, Gravity.TOP | Gravity.LEFT, 3,
                    LayoutParams.TYPE_STATUS_BAR_PANEL + 10);
        } else {
            SetLayout(resource, Gravity.TOP | Gravity.LEFT, 3,
                    LayoutParams.TYPE_SYSTEM_ERROR);
        }

        mRadarRightShowLayout = (RelativeLayout) mLayout.findViewById(R.id.radar_right_show_layout);
        mRadarRightHideLayout = (RelativeLayout) mLayout.findViewById(R.id.radar_right_hide_layout);
        //add lhr
        ImageButton imgBtn_temp = null;
        imgBtn_temp = (ImageButton) mLayout.findViewById(R.id.camera_change);
        if (imgBtn_temp != null) {
            imgBtn_temp.setOnClickListener(this);
        }
        imgBtn_temp = (ImageButton) mLayout.findViewById(R.id.camera_close);
        if (imgBtn_temp != null) {
            imgBtn_temp.setOnClickListener(this);
        }
        imgBtn_temp = null;
        Button btn_temp;
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_front);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        ArrayList<Button> mBackcarButtons = new ArrayList<>();
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button1));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button2));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button3));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button4));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button5));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button6));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button7));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button8));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button9));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button10));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button11));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button12));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button13));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button14));
        mBackcarButtons.add((Button) mLayout.findViewById(R.id.backcar_button15));

        for (int i = 0; i < mBackcarButtons.size(); i++) {
            if (mBackcarButtons.get(i) != null) {
                mBackcarButtons.get(i).setOnClickListener(this);
            }
        }
        mBackcarButtons.clear();
        mBackcarButtons = null;

		btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_rear);
		if (btn_temp != null) {
			btn_temp.setOnClickListener(this);
		}
		btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_left);
		if (btn_temp != null) {
			btn_temp.setOnClickListener(this);
		}
		btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_right);
		if (btn_temp != null) {
			btn_temp.setOnClickListener(this);
		}
		//kia buttons,add by lwl start
		kiaButtons = new ArrayList<>();
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set1));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set2));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set3));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set4));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set5));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set6));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set7));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_set8));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_page2_back));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_1));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_2));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_3));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_4));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_5));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3f_6));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_page3f_back));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_1));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_2));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_3));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_4));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_5));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_3r_6));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_page3r_back));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po_setting));

		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po1));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po2));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po3));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po4));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po5));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po6));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po7));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po8));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_po9));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poA));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poB));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poC));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poD));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poE));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_poF));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_p10));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_p80));
		kiaButtons.add((Button) mLayout.findViewById(R.id.kia_p81));

    
        for (Button mButton : kiaButtons) {
            if(mButton != null){
                mButton.setOnClickListener(this);
            }
        }
        kiaButtons.clear();
        kiaButtons = null;
        //kia buttons,add by lwl end
        btn_temp = (Button) mLayout.findViewById(R.id.quanjing_standard);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.quanjing_180view);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.quanjing_largerview);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.quanjing_autoview);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_left_right);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_vision_set);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.ctrl_360_serven);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.ctrl_360_eight);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_ce_haval);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_rear_haval);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        btn_temp = (Button) mLayout.findViewById(R.id.crtl_360_vertical_haval);
        if (btn_temp != null) {
            btn_temp.setOnClickListener(this);
        }
        //end
        if (sp != null) {
            pageViewShow((Integer) sp.get("RadarPageType", 1));
        }
        initTouchView();
        initBtn();
        if (mDataDecorder.getRadarUpdateAndInit() != null || mRadarUpdateAndInit != null) {
            if (mDataDecorder.getRadarUpdateAndInit() != null) {
                mRadarUpdateAndInit = mDataDecorder.getRadarUpdateAndInit();
            }
            mRadarUpdateAndInit.initView();
            mRadarUpdateAndInit.initView(mLayout, mContext);
        }
		// 这个两个车型改为在decoder里处理倒车相关按键
//		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_DZGOLF7) {
//			mRadarMuteHave = true;
//			initDZMTbtn();
//		}
//		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_17MOGOTAN) {
//			mHaveOrginalCarCamera = 1;
//			mRadarMuteHave = true;
//			initDZMTbtn();
//		}

        if (ishaveDynamic == true || ishavestatic == true) {
            vedioview = (SurfaceView) mLayout.findViewById(R.id.dynamicbackcarView);
            mmyView = new MyView(mLayout.getContext());
            InitCarInfo(carnumber);//
            InitDynamicCurve();
        }
    }

    private TouchVedioSet mTouchVedioSet = new TouchVedioSet();

    private class TouchVedioSet implements OnTouchListener {
        float mX = 0;
        float mY = 0;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            // TODO Auto-generated method stub
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mX = event.getX();
                    mY = event.getY();
                    Log.i("whj", "ACTION_DOWN x,y = " + mX + "," + mY);
                    break;
                case MotionEvent.ACTION_MOVE:
                    Log.i("whj", "ACTION_MOVE x,y = " + mX + "," + mY);
                    if(SystemInfo.getInstance().is1920x1200()){
                        if (Math.abs(event.getY() - mY) > 500) {
                            mIsVedioSet = true;
                            HideMsg();
                            Intent nIntent = new Intent(ACTION_SHOW_CAMERA_SET);
                            if (CanApp.GetInstance().getCanService() != null) {
                                Log.i("whj", "sendBroadcast ACTION_SHOW_CAMERA_SET");
                                CanApp.GetInstance().getCanService().sendBroadcast(nIntent);//LBW
                            }
                        }
                    }else {
                        if (Math.abs(event.getY() - mY) > 100) {
                            mIsVedioSet = true;
                            HideMsg();
                            Intent nIntent = new Intent(ACTION_SHOW_CAMERA_SET);
                            if (CanApp.GetInstance().getCanService() != null) {
                                Log.i("whj", "sendBroadcast ACTION_SHOW_CAMERA_SET");
                                CanApp.GetInstance().getCanService().sendBroadcast(nIntent);//LBW
                            }
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    mX = 0;
                    mY = 0;
                    break;
                default:
                    break;
            }
            return false;
        }
    }

    public static CanRadarVedioWindow getInst() {
        return gInst;
    }

    public void initDZMTbtn() {
        /*** 17款迈腾 ****/
        MTOnClick mtOnClick = new MTOnClick();
        OnSeekBarChangeListenerImp seekBarChangeListenerImp = new OnSeekBarChangeListenerImp();
        videotone_dz_btn_layout = mLayout.findViewById(R.id.videotone_dz_btn);
        if (videotone_dz_btn_layout != null) {
            videotone_dz_btn_layout.setVisibility(View.INVISIBLE);
        }
        videotone_dz_pro_layout = mLayout.findViewById(R.id.videotone_dz_pro);
        if (videotone_dz_pro_layout != null) {
            videotone_dz_pro_layout.setVisibility(View.INVISIBLE);
        }
        videotone_dz_layout = mLayout.findViewById(R.id.videotone_dz);
        if (videotone_dz_layout != null) {
            videotone_dz_layout.setVisibility(View.INVISIBLE);
        }
        camera_return = (ImageButton) mLayout.findViewById(R.id.camera_return);
        if (camera_return != null) {
            camera_return.setOnClickListener(mtOnClick);
        }
        camera_brightness = (ImageButton) mLayout.findViewById(R.id.camera_brightness);
        if (camera_brightness != null) {
            camera_brightness.setOnClickListener(mtOnClick);
        }
        camera_chroma = (ImageButton) mLayout.findViewById(R.id.camera_chroma);
        if (camera_chroma != null) {
            camera_chroma.setOnClickListener(mtOnClick);
        }
        camera_contrast_ratio = (ImageButton) mLayout.findViewById(R.id.camera_contrast_ratio);
        if (camera_contrast_ratio != null) {
            camera_contrast_ratio.setOnClickListener(mtOnClick);
        }

        seekBar_brightness = (SeekBar) mLayout.findViewById(R.id.seekBar_brightness);
        if (seekBar_brightness != null) {
            seekBar_brightness.setMax(40);
            seekBar_brightness.setOnSeekBarChangeListener(seekBarChangeListenerImp);
        }

        seekBar_chroma = (SeekBar) mLayout.findViewById(R.id.seekBar_chroma);
        if (seekBar_chroma != null) {
            seekBar_chroma.setMax(40);
            seekBar_chroma.setOnSeekBarChangeListener(seekBarChangeListenerImp);
        }
        seekBar_contrast_ratio = (SeekBar) mLayout.findViewById(R.id.seekBar_contrast_ratio);
        if (seekBar_contrast_ratio != null) {
            seekBar_contrast_ratio.setMax(40);
            seekBar_contrast_ratio.setOnSeekBarChangeListener(seekBarChangeListenerImp);
        }

        videoview_dz_layout = mLayout.findViewById(R.id.videoview_dz);
        if (videoview_dz_layout != null) {
            videoview_dz_layout.setVisibility(View.INVISIBLE);
        }
        camera_exit = (ImageButton) mLayout.findViewById(R.id.camera_exit);
        if (camera_exit != null) {
            camera_exit.setOnClickListener(mtOnClick);
        }
        camera_standard = (ImageButton) mLayout.findViewById(R.id.camera_standard);
        if (camera_standard != null) {
            camera_standard.setOnClickListener(mtOnClick);
        }
        camera_border = (ImageButton) mLayout.findViewById(R.id.camera_border);
        if (camera_border != null) {
            camera_border.setOnClickListener(mtOnClick);
        }
        camera_elevation = (ImageButton) mLayout.findViewById(R.id.camera_elevation);
        if (camera_elevation != null) {
            camera_elevation.setOnClickListener(mtOnClick);
        }
        camera_wide_angle = (ImageButton) mLayout.findViewById(R.id.camera_wide_angle);
        if (camera_wide_angle != null) {
            camera_wide_angle.setOnClickListener(mtOnClick);
        }
        camera_tone = (ImageButton) mLayout.findViewById(R.id.camera_tone);
        if (camera_tone != null) {
            camera_tone.setOnClickListener(mtOnClick);
        }

        mRadarMuteBtn = (ImageButton) mLayout.findViewById(R.id.mute_switch);
        if (mRadarMuteBtn != null) {
            mRadarMuteBtn.setOnClickListener(mtOnClick);
            if (mRadarMuteHave) {
                mRadarMuteBtn.setVisibility(View.VISIBLE);
            } else {
                mRadarMuteBtn.setVisibility(View.GONE);
            }
        }

        radarview_layout_frame = mLayout.findViewById(R.id.radarview_layout_frame);
        if (radarview_layout_frame != null) {
            radarview_layout_frame.setClickable(true);
            radarview_layout_frame.setOnTouchListener(new OnTouchListener() {
                @Override
                public boolean onTouch(View arg0, MotionEvent arg1) {
                    // TODO Auto-generated method stub
                    if (arg1.getAction() == MotionEvent.ACTION_DOWN) {
                        if (mHaveOrginalCarCamera == 1) {
                            hcnSendEmptyMessageDelayed(MessageOthers, 4000);
                            if (camera_showpageId == 0) {
                                showTonePage(false, true);
                                showVideoSetViewPage(true);
                            } else {
                                showTonePage(true, false);
                                showVideoSetViewPage(false);
                            }
                        }
                    }
                    if (mTouchVedioSet != null) {
                        mTouchVedioSet.onTouch(arg0, arg1);
                    }
                    return false;
                }
            });
        }
    }

    private void initTouchView() {
        radarview_layout_frame = mLayout.findViewById(R.id.radarview_layout_frame);
        if (radarview_layout_frame != null) {
            radarview_layout_frame.setClickable(true);
            radarview_layout_frame.setOnTouchListener(new OnTouchListener() {
                @SuppressLint("ClickableViewAccessibility")
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    // TODO Auto-generated method stub
                    if (mRadarOnTouch != null) {
                        mRadarOnTouch.OnTouch(v, event);
                    }
                    if (mTouchVedioSet != null) {
                        mTouchVedioSet.onTouch(v, event);
                    }
                    return false;
                }
            });
        }
    }

    public void showTonePage(boolean show, boolean showradar) {
        if (show) {
            pageViewShow(2);

            seekBar_brightness.setProgress(mBrightness - 0x1E);
            seekBar_chroma.setProgress(mChroma - 0x1E);
            seekBar_contrast_ratio.setProgress(mContrastRatio - 0x1E);

            if (videotone_dz_layout != null) {
                videotone_dz_layout.setVisibility(View.VISIBLE);
            }
            if (videotone_dz_btn_layout != null) {
                videotone_dz_btn_layout.setVisibility(View.VISIBLE);
            }
            videotone_dz_pro_layout = mLayout.findViewById(R.id.videotone_dz_pro);
            if (videotone_dz_pro_layout != null) {
                videotone_dz_pro_layout.setVisibility(View.INVISIBLE);
            }
            camera_showpageId = 1;
        } else {
            if (sp != null) {
                pageViewShow((Integer) sp.get("RadarPageType", 0));
            }

            if (videotone_dz_layout != null) {
                videotone_dz_layout.setVisibility(View.INVISIBLE);
            }
        }
    }

    public void showVideoSetViewPage(boolean show) {
        if (show) {
            if (videoview_dz_layout != null) {
                videoview_dz_layout.setVisibility(View.VISIBLE);   
            }
            camera_showpageId = 0;
        } else {
            if (videoview_dz_layout != null) {
                videoview_dz_layout.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void showSeekBar(int id) {
        videotone_dz_pro_layout = mLayout.findViewById(R.id.videotone_dz_pro);
        if (videotone_dz_pro_layout != null) {
            videotone_dz_pro_layout.setVisibility(View.VISIBLE);
        }
        if (id == R.id.camera_brightness) {
            seekBar_brightness.setVisibility(View.VISIBLE);
            seekBar_chroma.setVisibility(View.INVISIBLE);
            seekBar_contrast_ratio.setVisibility(View.INVISIBLE);
        } else if (id == R.id.camera_chroma) {
            seekBar_chroma.setVisibility(View.VISIBLE);
            seekBar_brightness.setVisibility(View.INVISIBLE);
            seekBar_contrast_ratio.setVisibility(View.INVISIBLE);
        } else if (id == R.id.camera_contrast_ratio) {
            seekBar_brightness.setVisibility(View.INVISIBLE);
            seekBar_chroma.setVisibility(View.INVISIBLE);
            seekBar_contrast_ratio.setVisibility(View.VISIBLE);
        } else {
            seekBar_brightness.setVisibility(View.INVISIBLE);
            seekBar_chroma.setVisibility(View.INVISIBLE);
            seekBar_contrast_ratio.setVisibility(View.INVISIBLE);
            videotone_dz_pro_layout.setVisibility(View.INVISIBLE);
        }
    }

    public void beforeHandleMessage(Message msg) {
        if (msg.what == MessageOthers) {
            showTonePage(false, false);
            showVideoSetViewPage(false);
        }
    }

    private class MTOnClick implements OnClickListener {
        @Override
        public void onClick(View arg0) {
            // TODO Auto-generated method stub
            hcnSendEmptyMessageDelayed(MessageOthers, 4000);
            switch (arg0.getId()) {
                case R.id.camera_return:
                    showTonePage(false, true);
                    showVideoSetViewPage(true);
                    return;
                case R.id.camera_brightness:
                    showSeekBar(R.id.camera_brightness);
                    return;
                case R.id.camera_chroma:
                    showSeekBar(R.id.camera_chroma);
                    return;
                case R.id.camera_contrast_ratio:
                    showSeekBar(R.id.camera_contrast_ratio);
                    return;
                case R.id.camera_exit:
                    // isExit = true;
                    showTonePage(false, false);
                    showVideoSetViewPage(false);
                    hcnSendEmptyMessage(MessageOthers);
                    return;
                case R.id.camera_tone:
                    showTonePage(true, false);
                    showVideoSetViewPage(false);
                    return;
            }
            if (mRadarOnClick != null) {
                mRadarOnClick.OnClick(arg0, 0, true);
                return;
            }
            switch (arg0.getId()) {
                case R.id.camera_standard:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x00, 0x01);
                    break;
                case R.id.camera_border:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x00, 0x02);
                    break;
                case R.id.camera_elevation:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x00, 0x07);
                    break;
                case R.id.camera_wide_angle:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x00, 0x08);
                    break;
                case R.id.mute_switch:
                    if (mRadarMute == 0x00) {
                        mDataDecorder.SendData(
                                CanDataBaseDecorder.canBusSendSetData, 0xab, 0x01);
                    } else {
                        mDataDecorder.SendData(
                                CanDataBaseDecorder.canBusSendSetData, 0xab, 0x00);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    void initBtn() {
        mBtnHideRightRadar = (ImageButton) mLayout.findViewById(R.id.btn_hide_right_radar);
        if (mBtnHideRightRadar != null) {
            mBtnHideRightRadar.setOnClickListener(this);
        }
        mBtnShowRightRadar = (ImageButton) mLayout.findViewById(R.id.btn_show_right_radar);
        if (mBtnShowRightRadar != null) {
            mBtnShowRightRadar.setOnClickListener(this);
        }

        switch (CanApp.getCanBusType()) {
            case AutoCanBusType.eCBT_XPDZ:
            case AutoCanBusType.eCBT_HW_VW:
            case AutoCanBusType.eCBT_RAISE_VW:
            case AutoCanBusType.eCBT_RAISE_VW_PQ_14PST_H:
            case AutoCanBusType.eCBT_BNR_VM:
            case AutoCanBusType.eCBT_BNR_VM_MT:
                mRadarMuteHave = true;
                mParkModeHave = true;

                mParkModeBtn = (ImageButton) mLayout.findViewById(R.id.park_switch);
                if (mParkModeBtn != null) {
                    mParkModeBtn.setOnClickListener(this);
                    mParkModeBtn.setVisibility(View.VISIBLE);
                }
                mRadarMuteBtn = (ImageButton) mLayout.findViewById(R.id.mute_switch);
                if (mRadarMuteBtn != null) {
                    mRadarMuteBtn.setOnClickListener(this);
                    mRadarMuteBtn.setVisibility(View.VISIBLE);
                }
                break;
            case AutoCanBusType.eCBT_16Civici: {
                LinearLayout layout = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
                if (layout != null) {
                    layout.setVisibility(View.VISIBLE);
                }

                mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
                mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
                mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
                mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);

                if (mHondaVideoNormal != null) {
                    mHondaVideoNormal.setOnClickListener(this);
                }
                if (mHondaVideoOverlook != null) {
                    mHondaVideoOverlook.setOnClickListener(this);
                }
                if (mHondaVideoWide != null) {
                    mHondaVideoWide.setOnClickListener(this);
                }
                if (mHondaVideoAllWide != null) {
                    mHondaVideoAllWide.setOnClickListener(this);
                }
            }
            break;
            case AutoCanBusType.eCBT_15KMR:
            case AutoCanBusType.eCBT_Prado:
            case AutoCanBusType.eCBT_XP_TOYOTA_12CAMRY:
            case AutoCanBusType.eCBT_XP_TOYOTA_18CAMRY:
            case AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_MANUAL:
            case AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_AUTO:
            case AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_MANUAL:
            case AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_AUTO:
            case AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_AUTO:
            case AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_MANUAL:
                RelativeLayout Rav4_Prado_AVM_Layout = (RelativeLayout) mLayout.findViewById(R.id.rav4_prado_avm);
                Rav4_Prado_AVM_Layout.setVisibility(View.VISIBLE);

                mBtn_RAV4_AVM_Left_Bottom = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_left_bottom);
                mBtn_RAV4_AVM_Mid_Bottom = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_mid_bottom);
                mBtn_RAV4_AVM_Right_Bottom = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_right_bottom);

                mBtn_RAV4_AVM_Left_Top = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_left_top);
                mBtn_RAV4_AVM_Mid_Top = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_mid_top);
                mBtn_RAV4_AVM_Right_Top = (Button) mLayout.findViewById(R.id.btn_rav4_prado_avm_right_top);

                mBtn_RAV4_AVM_Left_Bottom.setAlpha(0);
                mBtn_RAV4_AVM_Mid_Bottom.setAlpha(0);
                mBtn_RAV4_AVM_Right_Bottom.setAlpha(0);
                mBtn_RAV4_AVM_Left_Top.setAlpha(0);
                mBtn_RAV4_AVM_Mid_Top.setAlpha(0);
                mBtn_RAV4_AVM_Right_Top.setAlpha(0);

                mBtn_RAV4_AVM_Left_Bottom.setOnClickListener(this);
                mBtn_RAV4_AVM_Right_Bottom.setOnClickListener(this);
                mBtn_RAV4_AVM_Mid_Top.setOnClickListener(this);
                mBtn_RAV4_AVM_Mid_Bottom.setOnClickListener(this);
                mBtn_RAV4_AVM_Left_Top.setOnClickListener(this);
                mBtn_RAV4_AVM_Right_Top.setOnClickListener(this);
                break;
            case AutoCanBusType.eCBT_HDF1:
            case AutoCanBusType.eCBT_HW_17CRV:
            case AutoCanBusType.eCBT_HW_HONDA_19CRV:
            case AutoCanBusType.eCBT_HW_Fengfan: {
                mHonda360VedioMode = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
                if (mHonda360VedioMode != null) {
                    mHonda360VedioMode.setVisibility(View.VISIBLE);
                }

                mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
                mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
                mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
                mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);
                mHondaVideoAllWide.setVisibility(View.GONE);

                if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                    mHondaVideoNormal.setOnClickListener(this);
                    mHondaVideoOverlook.setOnClickListener(this);
                    mHondaVideoWide.setOnClickListener(this);

                    if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 1) {
                        mHondaVideoNormal.setSelected(true);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(false);
                    } else if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 2) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(true);
                        mHondaVideoWide.setSelected(false);
                    } else if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 0) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(true);
                    }
                }

                if (mHondaVideoAllWide != null) {
                    mHondaVideoAllWide.setOnClickListener(this);
                }
            }
            break;
            case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24: {
                mHonda360VedioMode = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
                if (mHonda360VedioMode != null) {
                    mHonda360VedioMode.setVisibility(View.GONE);
                }

                mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
                mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
                mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
                mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);
                mHondaVideoAllWide.setVisibility(View.GONE);

                if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                    mHondaVideoNormal.setOnClickListener(this);
                    mHondaVideoOverlook.setOnClickListener(this);
                    mHondaVideoWide.setOnClickListener(this);

                    if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 1) {
                        mHondaVideoNormal.setSelected(true);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(false);
                    } else if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 2) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(true);
                        mHondaVideoWide.setSelected(false);
                    } else if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 3) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(true);
                    }
                }

				if (mHondaVideoAllWide != null) {
					mHondaVideoAllWide.setOnClickListener(this);
				}
			}
			break;
			case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20: {
				mHonda360VedioMode = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
				if (mHonda360VedioMode != null) {
					mHonda360VedioMode.setVisibility(View.GONE);
				}

				mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
				mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
				mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
				mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);
				mHondaVideoAllWide.setVisibility(View.GONE);

				if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
					mHondaVideoNormal.setOnClickListener(this);
					mHondaVideoOverlook.setOnClickListener(this);
					mHondaVideoWide.setOnClickListener(this);

					if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 1) {
						mHondaVideoNormal.setSelected(true);
						mHondaVideoOverlook.setSelected(false);
						mHondaVideoWide.setSelected(false);
					} else if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 2) {
						mHondaVideoNormal.setSelected(false);
						mHondaVideoOverlook.setSelected(true);
						mHondaVideoWide.setSelected(false);
					} else if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 3) {
						mHondaVideoNormal.setSelected(false);
						mHondaVideoOverlook.setSelected(false);
						mHondaVideoWide.setSelected(true);
					}
				}

				if (mHondaVideoAllWide != null) {
					mHondaVideoAllWide.setOnClickListener(this);
				}
			}
			break;
			case AutoCanBusType.eCBT_HW_BAIC_HS_S6:
				mA360CameraMode = (LinearLayout) mLayout.findViewById(R.id.frlr_360_video);
				if (mA360CameraMode != null) {
					mA360CameraMode.setVisibility(View.VISIBLE);
				}

                mA360Front = (ImageView) mLayout.findViewById(R.id.a360_front);
                mA360Front.setVisibility(View.GONE);
                mA360Rear = (ImageView) mLayout.findViewById(R.id.a360_rear);
                mA360Rear.setVisibility(View.GONE);
                mA360Left = (ImageView) mLayout.findViewById(R.id.a360_left);
                mA360Left.setVisibility(View.GONE);
                mA360Right = (ImageView) mLayout.findViewById(R.id.a360_right);
                mA360Right.setVisibility(View.GONE);
                mA360Right.setImageResource(R.drawable.img_bigger_panorama);//在北汽幻速为放大功能按键
                mA360Home = (ImageView) mLayout.findViewById(R.id.a360_home);
                mA360Home.setVisibility(View.GONE);
                mA360Home.setImageResource(R.drawable.img_switch_panorama);//在北汽幻速s6为切换全景功能
                Log.e(TAG, "panoramadata:" + (((CanbusData_Baic) mDataDecorder.getCanbusData()).panoramaData));

                if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null && mA360Home != null) {
                    mA360Front.setOnClickListener(this);
                    mA360Rear.setOnClickListener(this);
                    mA360Left.setOnClickListener(this);
                    mA360Right.setOnClickListener(this);
                    mA360Home.setOnClickListener(this);
                }
                break;
            case AutoCanBusType.eCBT_HW_ZOTYE_X5:
                mA360CameraMode = (LinearLayout) mLayout.findViewById(R.id.frlr_360_video);
                if (mA360CameraMode != null) {
                    mA360CameraMode.setVisibility(View.VISIBLE);
                }

                mA360Front = (ImageView) mLayout.findViewById(R.id.a360_front);
                mA360Rear = (ImageView) mLayout.findViewById(R.id.a360_rear);
                mA360Left = (ImageView) mLayout.findViewById(R.id.a360_left);
                mA360Right = (ImageView) mLayout.findViewById(R.id.a360_right);
                mA360Home = (ImageView) mLayout.findViewById(R.id.a360_home);
                if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null && mA360Home != null) {
                    mA360Front.setOnClickListener(this);
                    mA360Rear.setOnClickListener(this);
                    mA360Left.setOnClickListener(this);
                    mA360Right.setOnClickListener(this);
                    mA360Home.setOnClickListener(this);
                }
                break;
            case AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH: {
                mA360CameraMode = (LinearLayout) mLayout.findViewById(R.id.frlr_360_video);
                if (mA360CameraMode != null) {
                    mA360CameraMode.setVisibility(View.VISIBLE);
                }

                mA360Front = (ImageView) mLayout.findViewById(R.id.a360_front);
                mA360Rear = (ImageView) mLayout.findViewById(R.id.a360_rear);
                mA360Left = (ImageView) mLayout.findViewById(R.id.a360_left);
                mA360Right = (ImageView) mLayout.findViewById(R.id.a360_right);
                mA360Home = (ImageView) mLayout.findViewById(R.id.a360_home);

                if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null && mA360Home != null) {
                    mA360Front.setOnClickListener(this);
                    mA360Rear.setOnClickListener(this);
                    mA360Left.setOnClickListener(this);
                    mA360Right.setOnClickListener(this);
                    mA360Home.setOnClickListener(this);
                    if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_front == 0x01) {
                        mA360Front.setSelected(true);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(false);
                    }
                    if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_rear == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(true);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(false);
                    }
                    if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_left == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(true);
                        mA360Right.setSelected(false);
                    }
                    if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_right == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(true);
                    }
                }
            }
            break;
            /*
            case AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX:
            case AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X:
            {
                mA360CameraMode = (LinearLayout) mLayout.findViewById(R.id.frlr_360_video);
                if (mA360CameraMode != null) {
                    mA360CameraMode.setVisibility(View.VISIBLE);
                }

                mA360Front = (ImageView) mLayout.findViewById(R.id.a360_front);
                mA360Rear = (ImageView) mLayout.findViewById(R.id.a360_rear);
                mA360Left = (ImageView) mLayout.findViewById(R.id.a360_left);
                mA360Right = (ImageView) mLayout.findViewById(R.id.a360_right);
                mA360Home = (ImageView) mLayout.findViewById(R.id.a360_home);
                mA360Home.setVisibility(View.GONE);

                if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null && mA360Home != null) {
                    mA360Front.setOnClickListener(this);
                    mA360Rear.setOnClickListener(this);
                    mA360Left.setOnClickListener(this);
                    mA360Right.setOnClickListener(this);

                    if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_front == 0x01) {
                        mA360Front.setSelected(true);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(false);
                    }
                    if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_rear == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(true);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(false);
                    }
                    if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_left == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(true);
                        mA360Right.setSelected(false);
                    }
                    if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_right == 0x01) {
                        mA360Front.setSelected(false);
                        mA360Rear.setSelected(false);
                        mA360Left.setSelected(false);
                        mA360Right.setSelected(true);
                    }
                }
            }
            break;*/
            case AutoCanBusType.eCBT_HW_HONDA_YAGE9: {
                mHonda360VedioMode = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
                if (mHonda360VedioMode != null) {
                    mHonda360VedioMode.setVisibility(View.VISIBLE);
                }

                mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
                mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
                mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
                mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);
                mHondaVideoAllWide.setVisibility(View.GONE);

                if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                    mHondaVideoNormal.setOnClickListener(this);
                    mHondaVideoOverlook.setOnClickListener(this);
                    mHondaVideoWide.setOnClickListener(this);

                    if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 1) {
                        mHondaVideoNormal.setSelected(true);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(false);
                    } else if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 2) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(true);
                        mHondaVideoWide.setSelected(false);
                    } else if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 0) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(true);
                    }
                }

                if (mHondaVideoAllWide != null) {
                    mHondaVideoAllWide.setOnClickListener(this);
                }
            }
            break;
            case AutoCanBusType.eCBT_HW_HONDA_15CRV_HI: {
                mHonda360VedioMode = (LinearLayout) mLayout.findViewById(R.id.honda_video_mode);
                if (mHonda360VedioMode != null) {
                    mHonda360VedioMode.setVisibility(View.VISIBLE);
                }

                mHondaVideoNormal = (ImageView) mLayout.findViewById(R.id.honda_video_normal);
                mHondaVideoOverlook = (ImageView) mLayout.findViewById(R.id.honda_video_overlook);
                mHondaVideoWide = (ImageView) mLayout.findViewById(R.id.honda_video_wide);
                mHondaVideoAllWide = (ImageView) mLayout.findViewById(R.id.honda_video_allwide);
                mHondaVideoAllWide.setVisibility(View.GONE);

                if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                    mHondaVideoNormal.setOnClickListener(this);
                    mHondaVideoOverlook.setOnClickListener(this);
                    mHondaVideoWide.setOnClickListener(this);

                    if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 1) {
                        mHondaVideoNormal.setSelected(true);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(false);
                    } else if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 2) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(true);
                        mHondaVideoWide.setSelected(false);
                    } else if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 0) {
                        mHondaVideoNormal.setSelected(false);
                        mHondaVideoOverlook.setSelected(false);
                        mHondaVideoWide.setSelected(true);
                    }
                }

                if (mHondaVideoAllWide != null) {
                    mHondaVideoAllWide.setOnClickListener(this);
                }
            }
            break;
            default:
                break;
        }
    }

    public void pageViewShow(int showId) {
        if (mRadarRightShowLayout != null && mRadarRightHideLayout != null) {
            if (showId == 0) {
                mRadarRightHideLayout.setVisibility(View.INVISIBLE);
                mRadarRightShowLayout.setVisibility(View.VISIBLE);

            } else if (showId == 1) {
                mRadarRightHideLayout.setVisibility(View.VISIBLE);
                mRadarRightShowLayout.setVisibility(View.INVISIBLE);
            } else {
                mRadarRightHideLayout.setVisibility(View.INVISIBLE);
                mRadarRightShowLayout.setVisibility(View.INVISIBLE);
            }
        }

        if (mHonda360VedioMode != null) {
            if (showId == 2) {
                mHonda360VedioMode.setVisibility(View.INVISIBLE);
            } else if (showId == 0) {
                mHonda360VedioMode.setVisibility(View.VISIBLE);
            }
        }
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_ZOTYE_X5) {
            if (mA360CameraMode != null) {
                if (showId == 2) {
                    mA360CameraMode.setVisibility(View.INVISIBLE);
                } else if (showId == 0) {
                    mA360CameraMode.setVisibility(View.VISIBLE);
                }
            }
        }
        RefreshUpdata();
    }

    public void clearData() {
        if (misRardar_16) {
            mFrontLeft = 0;
            mFrontRight = 0;
            mFrontMidLeft = 0;
            mFrontMidRight = 0;
            mFrontLeftWide = 0;
            mFrontRightWide = 0;
            mFrontLeftMidWide = 0;
            mFrontRightMidWide = 0;

            mRearLeft = 0;
            mRearRight = 0;
            mRearMidLeft = 0;
            mRearMidRight = 0;
            mRearLeftWide = 0;
            mRearRightWide = 0;
            mRearLeftMidWide = 0;
            mRearRightMidWide = 0;
        } else {
            mFrontLeft = 8;
            mFrontRight = 8;
            mFrontMidLeft = 8;
            mFrontMidRight = 8;
            mFrontLeftWide = 8;
            mFrontRightWide = 8;

            mRearLeft = 8;
            mRearRight = 8;
            mRearMidLeft = 8;
            mRearMidRight = 8;
            mRearLeftWide = 8;
            mRearRightWide = 8;
        }
    }

    @Override
    protected void Update() {
        // TODO Auto-generated method stub
        Log.i(TAG, "Update misRardar_16 = " + misRardar_16);
        RadarView mRadarview = (RadarView) mLayout.findViewById(R.id.radarview);
        if (CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_X7 ||
                CanApp.getCanBusType() == AutoCanBusType.OD_LANDWIND_XIAOYAO) {
            ((Landwind_DataDecorder) mDataDecorder).initRadarBtnsVisibility();
        }

        if (mRadarview != null) {
            RadarView.setIsRardar_16(misRardar_16);
            if (mChangFirst) {
                if (mChangLayout == 0) {
                    ImageView imagefullbg = (ImageView) mLayout.findViewById(R.id.radarbgfull);
                    imagefullbg.setVisibility(View.VISIBLE);
                    ImageView imagebg = (ImageView) mLayout.findViewById(R.id.radarbg);
                    imagebg.setVisibility(View.INVISIBLE);
                } else if (mChangLayout == 1) {
                    ImageView imagefullbg = (ImageView) mLayout.findViewById(R.id.radarbgfull);
                    imagefullbg.setVisibility(View.INVISIBLE);
                    ImageView imagebg = (ImageView) mLayout.findViewById(R.id.radarbg);
                    imagebg.setVisibility(View.VISIBLE);
                }
                mRadarview.setTYPE(mChangLayout);
                mChangFirst = false;
            }
            Log.i(TAG, "Update getIsRardar_16 = " + RadarView.getIsRardar_16());
            if (RadarView.getIsRardar_16()) {
                byte[] data = {(byte) mFrontLeftMidWide, (byte) mFrontLeftWide,
                        (byte) mFrontLeft, (byte) mFrontRight,
                        (byte) mFrontRightWide, (byte) mFrontRightMidWide,
                        (byte) mFrontMidLeft, (byte) mFrontMidRight,
                        (byte) mRearRightWide, (byte) mRearRightMidWide,
                        (byte) mRearRight, (byte) mRearLeft,
                        (byte) mRearLeftWide, (byte) mRearLeftMidWide,
                        (byte) mRearMidLeft, (byte) mRearMidRight,
                };
                mRadarview.setRadarData_16(data);
                Log.i(TAG, Arrays.toString(data));
            } else {
                byte[] data = {(byte) mFrontLeftWide, (byte) mFrontLeft,
                        (byte) mFrontMidLeft, (byte) mFrontMidRight,
                        (byte) mFrontRight, (byte) mFrontRightWide,
                        (byte) mRearLeftWide, (byte) mRearLeft,
                        (byte) mRearMidLeft, (byte) mRearMidRight,
                        (byte) mRearRight, (byte) mRearRightWide};
                mRadarview.setRadarData(data);
            }
        }
        if (mRadarUpdateAndInit != null) {
            mRadarUpdateAndInit.update();
        }
        if (mRadarMuteHave && mRadarMuteBtn != null) {
            if (mRadarMute == 1) {
                mRadarMuteBtn.setImageResource(R.drawable.muteonselector);
            } else {
                mRadarMuteBtn.setImageResource(R.drawable.muteoffselector);
            }
        }

        if (mParkModeHave && mParkModeBtn != null) {
            if (mParkMode == 1) {
                mParkModeBtn.setImageResource(R.drawable.parkroadsideselector);
            } else {
                mParkModeBtn.setImageResource(R.drawable.parkstandselector);
            }
        }

		// 这个两个车型改为在decoder里处理倒车相关按键
//
//		if ((CanApp.getCanBusType() == AutoCanBusType.eCBT_DZGOLF7
//				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_17MOGOTAN)
//				&& firstpark) {
//			if (mHaveOrginalCarCamera == 1) {
//				hcnSendEmptyMessageDelayed(MessageOthers, 4000);
//				camera_showpageId = 0;
//				showTonePage(false, true);
//				showVideoSetViewPage(true);
//			} else {
//				showTonePage(false, true);
//				showVideoSetViewPage(false);
//			}
//			firstpark = false;
//		}

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                || AutoCanBusType.eCBT_HW_HONDA_19CRV == CanApp.getCanBusType()
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan) {
            if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 1) {
                    mHondaVideoNormal.setSelected(true);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(false);
                } else if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 2) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(true);
                    mHondaVideoWide.setSelected(false);
                } else if (((HDF1DataDecorder) mDataDecorder).getCameraMode() == 0) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_YAGE9) {
            if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 1) {
                    mHondaVideoNormal.setSelected(true);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(false);
                } else if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 2) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(true);
                    mHondaVideoWide.setSelected(false);
                } else if (((Yage9DataDecoder) mDataDecorder).getCameraMode() == 0) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
            if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null) {
                if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_front == 0x01) {
                    mA360Front.setSelected(true);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(false);
                }
                if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_rear == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(true);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(false);
                }
                if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_left == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(true);
                    mA360Right.setSelected(false);
                }
                if (((CanbusData_17X80) (mDataDecorder.getCanbusData())).mA360_right == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X) {
            if (mA360Front != null && mA360Rear != null && mA360Left != null && mA360Right != null) {
                if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_front == 0x01) {
                    mA360Front.setSelected(true);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(false);
                }
                if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_rear == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(true);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(false);
                }
                if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_left == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(true);
                    mA360Right.setSelected(false);
                }
                if (((HW_CanData_Chery) (mDataDecorder.getCanbusData())).mA360_right == 0x01) {
                    mA360Front.setSelected(false);
                    mA360Rear.setSelected(false);
                    mA360Left.setSelected(false);
                    mA360Right.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15CRV_HI) {
            if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 1) {
                    mHondaVideoNormal.setSelected(true);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(false);
                } else if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 2) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(true);
                    mHondaVideoWide.setSelected(false);
                } else if (((CRV15High_DataDecoder) mDataDecorder).getCameraMode() == 0) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_HS_S6) {
            if (((CanbusData_Baic) mDataDecorder.getCanbusData()).panoramaData == 0) {
                mA360Right.setVisibility(View.GONE);
                mA360Home.setVisibility(View.GONE);
            } else if (((CanbusData_Baic) mDataDecorder.getCanbusData()).panoramaData == 1) {
                mA360Right.setVisibility(View.GONE);
                mA360Home.setVisibility(View.VISIBLE);
            } else if (((CanbusData_Baic) mDataDecorder.getCanbusData()).panoramaData == 2) {
                mA360Right.setVisibility(View.VISIBLE);
                mA360Home.setVisibility(View.VISIBLE);
            }
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20) {
            if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 0) {
                    mHondaVideoNormal.setSelected(true);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(false);
                } else if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 1) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(true);
                    mHondaVideoWide.setSelected(false);
                } else if (((XBSHondaYage9_20Decoder) mDataDecorder).getCameraMode() == 2) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(true);
                }
            }
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
            if (mHondaVideoNormal != null && mHondaVideoOverlook != null && mHondaVideoWide != null) {
                if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 1) {
                    mHondaVideoNormal.setSelected(true);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(false);
                } else if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 2) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(true);
                    mHondaVideoWide.setSelected(false);
                } else if (((XBSHondaYage9_24Decoder) mDataDecorder).getCameraMode() == 3) {
                    mHondaVideoNormal.setSelected(false);
                    mHondaVideoOverlook.setSelected(false);
                    mHondaVideoWide.setSelected(true);
                }
            }
        }
        //add by lwl start
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7) {
            refreshKiaButton();
        }
    }

    private void refreshKiaButton() {
        Sonata8DataDecoder data_kia = (Sonata8DataDecoder) mDataDecorder;
        if (data_kia.kia_set1 == 1)
            mLayout.findViewById(R.id.kia_set1).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_set1).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_set2 == 1)
            mLayout.findViewById(R.id.kia_set2).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_set2).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3f_1 == 1)
            mLayout.findViewById(R.id.kia_3f_1).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3f_1).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3f_2 == 1)
            mLayout.findViewById(R.id.kia_3f_2).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3f_2).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3f_3 == 1)
            mLayout.findViewById(R.id.kia_3f_3).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3f_3).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3f_4 == 1)
            mLayout.findViewById(R.id.kia_3f_4).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3f_4).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3r_1 == 1)
            mLayout.findViewById(R.id.kia_3r_1).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3r_1).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3r_2 == 1)
            mLayout.findViewById(R.id.kia_3r_2).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3r_2).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3r_3 == 1)
            mLayout.findViewById(R.id.kia_3r_3).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3r_3).setBackgroundResource(R.drawable.kmrsmall_n);

        if (data_kia.kia_3r_4 == 1)
            mLayout.findViewById(R.id.kia_3r_4).setBackgroundResource(R.drawable.kmrsmall_p);
        else
            mLayout.findViewById(R.id.kia_3r_4).setBackgroundResource(R.drawable.kmrsmall_n);
    }
    //add by lwl end

	/**
	 * 设置雷达显示隐藏状态
	 *
	 * @param displayMode 0:显示雷达 1:隐藏雷达,可手动切换 2:完全不显示
	 * @param bSwitchHide 当雷达处于显示状态，是否可以隐藏雷达
	 */
	public void SetRadarDisplay(int displayMode, boolean bSwitchHide) {
		if ( (SystemInfo.getInstance().isAC8257()
				|| SystemInfo.getInstance().isUIS8581()
				|| SystemInfo.getInstance().isSM6225() ) && SystemInfo.getInstance().hasAVM()) {
			displayMode = 2;
		}
		final int mode = displayMode;
		final boolean bHide = bSwitchHide;
		if (mDataDecorder != null) {
			mDataDecorder.mHandler.post(new Runnable() {
				@Override
				public void run() {
					pageViewShow(mode);
					mCanSwitch = bHide;
				}
			});
		}
	}

    public void BtnShowOrHideRightRadar(int rid) {
        if (rid == R.id.btn_hide_right_radar) {
            if (mCanSwitch) {
                pageViewShow(1);
                if (sp != null) {
                    sp.put("RadarPageType", 1);
                }
            }
        } else if (rid == R.id.btn_show_right_radar) {
            if (mCanSwitch) {
                pageViewShow(0);
                if (sp != null) {
                    sp.put("RadarPageType", 0);
                }
            }
        }
    }

    @Override
    public void onClick(View v) {
        //BESTURN 17X80  ZOTYPE X5  ARRIZO GX
        if (mA360Front != null && v == mA360Front) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x02;
            data[1] = (byte) 0xFD;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
                data[2] = (byte) 0x02;
                data[3] = (byte) 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_X5) {
                data[2] = 0x03;
                data[3] = 0x04;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X) {
                data[2] = 0x04;
                data[3] = 0x04;
            }
            mDataDecorder.sendCmdToCan(data, data.length);
            data = null;
        }
        if (mA360Rear != null && v == mA360Rear) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x02;
            data[1] = (byte) 0xFD;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
                data[2] = (byte) 0x02;
                data[3] = (byte) 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_X5) {
                data[2] = 0x03;
                data[3] = 0x05;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X) {
                data[2] = 0x04;
                data[3] = 0x05;
            }
            mDataDecorder.sendCmdToCan(data, data.length);
            data = null;
        }
        if (mA360Left != null && v == mA360Left) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x02;
            data[1] = (byte) 0xFD;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
                data[2] = (byte) 0x02;
                data[3] = (byte) 0x03;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_X5) {
                data[2] = 0x03;
                data[3] = 0x06;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X) {
                data[2] = 0x04;
                data[3] = 0x06;
            }
            mDataDecorder.sendCmdToCan(data, data.length);
            data = null;
        }
        if (mA360Right != null && v == mA360Right) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_HS_S6) {
                byte[] data = new byte[4];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x0B;
                data[3] = 0x01;
                mDataDecorder.sendCmdToCan(data, data.length);
            } else {
                byte[] data = new byte[4];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xFD;
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
                    data[2] = (byte) 0x02;
                    data[3] = (byte) 0x04;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_X5) {
                    data[2] = 0x03;
                    data[3] = 0x07;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X) {
                    data[2] = 0x04;
                    data[3] = 0x07;
                }
                mDataDecorder.sendCmdToCan(data, data.length);
                data = null;
            }
        }

        if (mA360Home != null && v == mA360Home) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAIC_HS_S6) {
                byte[] data = new byte[4];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x0B;
                data[3] = 0x02;
                mDataDecorder.sendCmdToCan(data, data.length);
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH) {
                mDataDecorder.handle360Video(false);
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_ZOTYE_X5) {
//				if(mDataDecorder.mbackCarStatus != mDataDecorder.START){	
                byte[] data = new byte[4];
                data[0] = (byte) 0x02;
                data[1] = (byte) 0xFD;
                data[2] = 0x03;
                data[3] = 0x03;
                mDataDecorder.sendCmdToCan(data, data.length);
                mDataDecorder.handle360Video(false);
//				}
            }
        }

        // TODO Auto-generated method stub
        if (mRadarOnClick != null) {
            mRadarOnClick.OnClick(v, 0, true);
            return;
        }
        if (v == mBtnHideRightRadar) {
            if (mCanSwitch) {
                pageViewShow(1);
                if (sp != null) {
                    sp.put("RadarPageType", 1);
                }
            }
        } else if (v == mBtnShowRightRadar) {
            if (mCanSwitch) {
                pageViewShow(0);
                if (sp != null) {
                    sp.put("RadarPageType", 0);
                }
            }
        } else if (v == mRadarMuteBtn) {// 大众通用和 Golf7
            if (AutoCanBusType.eCBT_BNR_VM == CanApp.getCanBusType()
                    || AutoCanBusType.eCBT_BNR_VM_MT == CanApp.getCanBusType()) {
                if (mRadarMute == 0x00) {
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                            0x00, 0x00);
                } else {
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                            0x00, 0x01);
                }
            } else {
                if (mRadarMute == 0x00) {
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                            0x00, 0x01);
                } else {
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                            0x00, 0x00);
                }
            }
        } else if (v == mParkModeBtn) {// 大众通用和 Golf7
            if (mParkMode == 0) {
                mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                        0x02, 0x01);
                mParkMode = 0x01;
                mParkModeBtn.setImageResource(R.drawable.parkroadsideselector);
            } else {
                mDataDecorder.SendData(CanDataBaseDecorder.canBusSendSetData,
                        0x02, 0x00);
                mParkMode = 0x00;
                mParkModeBtn.setImageResource(R.drawable.parkstandselector);
            }
        } else if (v == mHondaVideoOverlook) {// 本田 俯视
            byte[] data = new byte[4];
            byte[] xbs_yage_data = new byte[3];
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                    || AutoCanBusType.eCBT_HW_HONDA_19CRV == CanApp.getCanBusType()
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15CRV_HI) {
                data[0] = 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x03;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_YAGE9) {
                data[0] = 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x06;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20) {
                xbs_yage_data[0] = (byte) 0x84;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                xbs_yage_data[0] = (byte) 0x8A;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x02;
            } else {
                data[0] = (byte) 0xC6;
                data[1] = 0x02;
                data[2] = 0x40;
                data[3] = 0x02;
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                mDataDecorder.sendCmdToCan(xbs_yage_data, xbs_yage_data.length);
            } else {
                mDataDecorder.sendCmdToCan(data, data.length);
            }
        } else if (v == mHondaVideoNormal) {//标准
            byte[] data = {(byte) 0xC6, 0x02, 0x40, 0x00};
            byte[] xbs_yage_data = new byte[3];
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                    || AutoCanBusType.eCBT_HW_HONDA_19CRV == CanApp.getCanBusType()
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15CRV_HI) {
                data[1] = (byte) 0xF2;
                data[0] = 0x02;
                data[2] = 0x02;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_YAGE9) {
                data[0] = 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x05;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20) {
                xbs_yage_data[0] = (byte) 0x84;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x00;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                xbs_yage_data[0] = (byte) 0x8A;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x01;
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                mDataDecorder.sendCmdToCan(xbs_yage_data, xbs_yage_data.length);
            } else {
                mDataDecorder.sendCmdToCan(data, data.length);
            }
        } else if (v == mHondaVideoWide) {//广角
            byte[] data = {(byte) 0xC6, 0x02, 0x40, 0x01};
            byte[] xbs_yage_data = new byte[3];
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                    || AutoCanBusType.eCBT_HW_HONDA_19CRV == CanApp.getCanBusType()
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_15CRV_HI) {
                data[1] = (byte) 0xF2;
                data[0] = 0x02;
                data[2] = 0x01;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_HONDA_YAGE9) {
                data[0] = 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x04;
                data[3] = (byte) 0xFF;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20) {
                xbs_yage_data[0] = (byte) 0x84;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                xbs_yage_data[0] = (byte) 0x8A;
                xbs_yage_data[1] = 0x01;
                xbs_yage_data[2] = 0x03;
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24) {
                mDataDecorder.sendCmdToCan(xbs_yage_data, xbs_yage_data.length);
            } else {
                mDataDecorder.sendCmdToCan(data, data.length);
            }
        } else if (v == mHondaVideoAllWide) {
            byte[] data = {(byte) 0xC6, 0x02, 0x40, 0x03};
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HDF1
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_17CRV
                    || AutoCanBusType.eCBT_HW_HONDA_19CRV == CanApp.getCanBusType()
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_Fengfan) {
                return;
            }
            mDataDecorder.sendCmdToCan(data, data.length);
        } else if (v == mBtn_RAV4_AVM_Left_Bottom) {// 丰田RAV4和普拉多
            byte[] data = {(byte) 0x83, 0x02, 0x21, 0x02};// 100/010
            mDataDecorder.sendCmdToCan(data, data.length);
        } else if (v == mBtn_RAV4_AVM_Mid_Bottom) {
            byte[] data = {(byte) 0x83, 0x02, 0x21, 0x01};// 111
            mDataDecorder.sendCmdToCan(data, data.length);
        } else if (v == mBtn_RAV4_AVM_Right_Bottom) {
            byte[] data = {(byte) 0x83, 0x02, 0x21, 0x03};// 011/101
            mDataDecorder.sendCmdToCan(data, data.length);
        } else if (v == mBtn_RAV4_AVM_Left_Top) {
            byte[] data = {(byte) 0x83, 0x02, 0x21, 0x01};// 001
            mDataDecorder.sendCmdToCan(data, data.length);
        } else if (v == mBtn_RAV4_AVM_Mid_Top) {
        } else if (v == mBtn_RAV4_AVM_Right_Top) {
            byte[] data = {(byte) 0x83, 0x02, 0x21, 0x06};// 110
            mDataDecorder.sendCmdToCan(data, data.length);
        }
    }

    private class OnSeekBarChangeListenerImp implements
            SeekBar.OnSeekBarChangeListener {
        // 触发操作，拖动
        public void onProgressChanged(SeekBar seekBar, int progress,
                                      boolean fromUser) {
            hcnSendEmptyMessageDelayed(MessageOthers, 4000);
            if (mRadarOnClick != null) {
                mRadarOnClick.OnClick(seekBar, progress, fromUser);
                return;
            }

            switch (seekBar.getId()) {
                case R.id.seekBar_brightness:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x01, 0x1E + progress);
                    break;
                case R.id.seekBar_chroma:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x02, 0x1E + progress);
                    break;
                case R.id.seekBar_contrast_ratio:
                    mDataDecorder.SendData(CanDataBaseDecorder.canBusSwitchView, 0x03, 0x1E + progress);
                    break;
            }
        }

        // 表示进度条刚开始拖动，开始拖动时候触发的操作
        public void onStartTrackingTouch(SeekBar seekBar) {

        }

        // 停止拖动时候
        public void onStopTrackingTouch(SeekBar seekBar) {
            // TODO Auto-generated method stub
        }
    }

    public void UpdateFordActivePark(boolean show, int leftimageId, int rightimageId, int maintextId, int msgBoxID) {
        if (mFordActiveParkLayout == null) {
            mFordActiveParkLayout = (RelativeLayout) mLayout.findViewById(R.id.ford12_active_park);
        }
        if (mLeftImage == null) {
            mLeftImage = (ImageView) mLayout.findViewById(R.id.left_image);
        }
        if (mRightImage == null) {
            mRightImage = (ImageView) mLayout.findViewById(R.id.right_image);
        }
        if (mMainTextView == null) {
            mMainTextView = (TextView) mLayout.findViewById(R.id.mainText);
        }
        if (mMsgBoxTextView == null) {
            mMsgBoxTextView = (TextView) mLayout.findViewById(R.id.msgbox);
        }
        if (show) {
            if (leftimageId >= 0) {
                mLeftImage.setImageResource(leftimageId);
            }
            if (rightimageId >= 0) {
                mRightImage.setImageResource(rightimageId);
            }
            if (maintextId > 0) {
                mMainTextView.setText(maintextId);
            }
            if (msgBoxID > 0) {
                mMsgBoxTextView.setText(msgBoxID);
                mMsgBoxTextView.setVisibility(View.VISIBLE);
            } else {
                mMsgBoxTextView.setVisibility(View.INVISIBLE);
            }
            mFordActiveParkLayout.setVisibility(View.VISIBLE);
        } else {
            mFordActiveParkLayout.setVisibility(View.GONE);
        }
        RefreshUpdata();
    }

    class MyView extends SurfaceView implements SurfaceHolder.Callback {
        Bitmap mbitmap = Bitmap.createBitmap(200, 100, Config.ARGB_8888);
        Canvas c = new Canvas(mbitmap);

        public MyView(Context context) {
            super(context);
            // TODO Auto-generated constructor stub
            holder = vedioview.getHolder();
            holder.setFormat(PixelFormat.TRANSLUCENT);
            p = new Paint();
            holder.addCallback(this);
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            // TODO Auto-generated method stub
            myThread.isRun = true;
        }

        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            // TODO Auto-generated method stub
            if (Settings.System.getInt(CanApp.GetInstance().getContentResolver(), HConfig.rev_dynamic_line, 0) == 0) {
                ishaveDynamic = false;
            } else {
                ishaveDynamic = true;
            }
            myThread = new MyThread(holder);
            myThread.start();
            myThread.isRun = true;
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) { //
            // TODO Auto-generated method stub
            myThread.isRun = false;
        }
    }

    class MyThread extends Thread {
        private SurfaceHolder holder;
        public boolean isRun;

        public MyThread(SurfaceHolder holder) {
            this.holder = holder;
            isRun = true;
        }

        @Override
        public void run() {
            while (isRun) {
                if (bdraw == true) {
                    try {
                        synchronized (holder) {
                            c = holder.lockCanvas();//
                            c.drawColor(Color.TRANSPARENT, Mode.CLEAR);
                            ShowBackCarAutoTrajectory();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        if (c != null) {
                            holder.unlockCanvasAndPost(c);
                        }
                    }
                    bdraw = false;
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * angle 0到54 范围
     * direction:
     * -1 右
     * 1 左
     */
    String old_str_eps = "";
    public void UpdateBackCarView(int direction, char angle) {
        //反向开关 打开
        if (getDirectionFromSetting() == 1) {
            if (direction == -1) {
                direction = 1;
            } else if (direction == 1) {
                direction = -1;
            }
        }

		//如果轨迹数据来自睿志诚通用协议。则由 RaiseDataDecoder 解析数据写属性。
		if ((SystemInfo.getInstance().isAC8257()
				|| SystemInfo.getInstance().isMT8163()
				|| SystemInfo.getInstance().isUIS8581()
				|| SystemInfo.getInstance().isSM6225())
				&& !AvmContants.CAR_RAISE_ANGEL_DATA_FROM_0X7D) {
			String str_eps;
			if (direction == 1) {
				str_eps = "" + ((int) angle) * 10; //360 左为+
			} else {
				str_eps = "-" + ((int) angle) * 10;//360 右为-
			}
			if (Settings.System.getInt(CanApp.GetInstance().getContentResolver(), HConfig.rev_dynamic_line, 0) == 1) {
				Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE,str_eps);
				if(!old_str_eps.equals(str_eps)){
					old_str_eps = str_eps;
					Util.setProperties();
				}
			}
		}
		if (direction != 0) {
			CanRadarVedioWindow.getInst().Setl(direction);
			CanRadarVedioWindow.getInst().SetAlpha((float) angle);
		}
		bdraw = true;
	}

    /**
     * 0 正向。1 反向。
     *
     * @return
     */
    public int getDirectionFromSetting() {
        int derectionFlag = 0;
        try {
            derectionFlag = android.provider.Settings.System.getInt(CanApp.GetInstance().getContentResolver(), "set_direction", 0);

        } catch (Exception e) {
        }
        return derectionFlag;
    }

    void DrawLine(int nextx, int nexty, int x, int y, HCColor color) {
        g_color = color;
        g_nextx = nextx;
        g_nexty = nexty;
        g_x = x;
        g_y = y;
        p.setARGB(255, g_color.r, g_color.g, g_color.b);
        c.drawLine(g_nextx, g_nexty, g_x, g_y, p);
    }

    void ShowBackCarAutoTrajectory() {
        if (ishavestatic == true) {
            DrawLines(true);
        } else if (ishaveDynamic == true) {
            DrawCurves(true);
        }
    }

    void DrawCurves(Boolean bReDraw) {
        ComputeDynamicCurve();
        ArrayList<Point> inBoardWheelPTSet = GetInboardWheelSrcPointSet();
        ArrayList<Point> outBoardWheelPTSet = GetOutboardWheelSrcPointSet();

        DrawPixels(vedioview, inBoardWheelPTSet, EPTType.eInBoard);
        DrawPixels(vedioview, outBoardWheelPTSet, EPTType.eOutBoard);
        // 获取内部横线点集
        int insize = inBoardWheelPTSet.size();
        int outsize = outBoardWheelPTSet.size();
        ArrayList<Point> inPointSet = new ArrayList<Point>();
        ArrayList<Point> outPointSet = new ArrayList<Point>();
        for (int i = 0; i < insize; i++) {
            if (inBoardWheelPTSet.get(i).x > 0) {
                inPointSet.add(inBoardWheelPTSet.get(i));
            }
        }
        for (int i = 0; i < insize; i++) {
            if (outBoardWheelPTSet.get(i).x > 0) {
                outPointSet.add(outBoardWheelPTSet.get(i));
            }
        }
        // 获取间隔后的内部横线点集
        ArrayList<Point> in2PointSet = new ArrayList<Point>();
        ArrayList<Point> out2PointSet = new ArrayList<Point>();
        int newinsize = inPointSet.size();
        int newoutsize = outPointSet.size();
        int pointspace = 5;
        int linelen = 80;
        int linespace = 20;
        for (int i = 0; i < newinsize - 1; i = i + pointspace) {
            in2PointSet.add(inPointSet.get(i));
        }
        for (int i = 0; i < newoutsize - 1; i = i + pointspace) {
            out2PointSet.add(outPointSet.get(i));
        }
        int inx = 0;
        int iny = 0;
        for (int i = 0; i < in2PointSet.size(); i++) {
            inx = in2PointSet.get(i).x;
            iny = in2PointSet.get(i).y;
            if (in2PointSet.get(0).x > in2PointSet.get(1).x) {
                // 右转
                DrawLine(inx - linespace, iny, inx - linelen, iny, g_colorArray[5]);
            } else {// 左转
                DrawLine(inx + linespace, iny, inx + linelen, iny, g_colorArray[5]);
            }
        }
        int outx = 0;
        int outy = 0;
        for (int i = 0; i < out2PointSet.size(); i++) {
            outx = out2PointSet.get(i).x;
            outy = out2PointSet.get(i).y;
            if (out2PointSet.get(0).x > out2PointSet.get(1).x) {
                // 右转
                DrawLine(outx - linespace, outy, outx - linelen, outy, g_colorArray[5]);
            } else {// 左转
                DrawLine(outx + linespace, outy, outx + linelen, outy, g_colorArray[5]);
            }
        }
        DrawLine(outx, outy, inx, outy, g_colorArray[5]);
    }

    void DrawLines(Boolean bReDraw) {
        ComputeBackCarLine();
        // //����ֱ��
        ArrayList<Point> rightWheelPTSet = GetRightWheelSrcPointSet();
        ArrayList<Point> leftWheelPTSet = GetLeftWheelSrcPointSet();

        DrawPixels(vedioview, rightWheelPTSet, EPTType.eRightBoard);
        DrawPixels(vedioview, leftWheelPTSet, EPTType.eLeftBoard);

        for (int i = 0; i < 5; i++) {
            // //rightWheelPTSet.get(i).x=rightWheelPTSet.get(i).x-1024/2;
            DrawLine(rightWheelPTSet.get(i).x, rightWheelPTSet.get(i).y - 2,
                    leftWheelPTSet.get(i).x, leftWheelPTSet.get(i).y - 2,
                    g_colorArray[i]);
            DrawLine(rightWheelPTSet.get(i).x, rightWheelPTSet.get(i).y - 1,
                    leftWheelPTSet.get(i).x, leftWheelPTSet.get(i).y - 1,
                    g_colorArray[i]);
            DrawLine(rightWheelPTSet.get(i).x, rightWheelPTSet.get(i).y,
                    leftWheelPTSet.get(i).x, leftWheelPTSet.get(i).y,
                    g_colorArray[i]);
            DrawLine(rightWheelPTSet.get(i).x, rightWheelPTSet.get(i).y + 1,
                    leftWheelPTSet.get(i).x, leftWheelPTSet.get(i).y + 1,
                    g_colorArray[i]);
            DrawLine(rightWheelPTSet.get(i).x, rightWheelPTSet.get(i).y + 2,
                    leftWheelPTSet.get(i).x, leftWheelPTSet.get(i).y + 2,
                    g_colorArray[i]);
        }
    }

    Boolean IsValidatePT(Point pt) {
        if (pt.x <= 0 || pt.x >= m_nScrWidth || pt.y <= 0
                || pt.y >= m_nScrHeight) {
            return false;
        }
        return true;
    }

    void DrawPixels(SurfaceView vedioview, ArrayList<Point> ptSets, EPTType ePType) {
        Iterator<Point> it;
        HCColor color = new HCColor(0, 0, 0);
        Point tempPoint1 = null, tempPoint2 = null, temp = null;
        it = ptSets.iterator();

        temp = it.next();
        for (; it.hasNext(); ) {
            if (it.hasNext()) {
                tempPoint1 = temp;

                if (it.hasNext()) {
                    tempPoint2 = it.next();
                    temp = tempPoint2;
                } else {
                    break;
                }

//                Log.i(TAG, "tempPoint1=" + String.valueOf(tempPoint1) + " ,"
//                        + "  tempPoint2= " + String.valueOf(tempPoint2));
                if (IsValidatePT(tempPoint1) && IsValidatePT(tempPoint2)) {
                    if (tempPoint2.y > ptSets.get(0).y) {
                        color = g_colorArray[0];
                    } else if (tempPoint2.y > ptSets.get(1).y) {
                        color = g_colorArray[1];
                    } else if (tempPoint2.y > ptSets.get(2).y) {
                        color = g_colorArray[2];
                    } else {
                        if (EPTType.eInBoard == ePType
                                || EPTType.eOutBoard == ePType) {
                            color.SetRGB(0XFF, 0XA5, 0);
                        } else {
                            color = g_colorArray[3];
                        }
                    }

                    if (EPTType.eLeftBoard == ePType
                            || EPTType.eInBoard == ePType) {
                        DrawLine(tempPoint2.x - 1, tempPoint2.y,
                                tempPoint1.x - 1, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 2, tempPoint2.y,
                                tempPoint1.x - 2, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 3, tempPoint2.y,
                                tempPoint1.x - 3, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 4, tempPoint2.y,
                                tempPoint1.x - 4, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 5, tempPoint2.y,
                                tempPoint1.x - 5, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 6, tempPoint2.y,
                                tempPoint1.x - 6, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 7, tempPoint2.y,
                                tempPoint1.x - 7, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 8, tempPoint2.y,
                                tempPoint1.x - 8, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 9, tempPoint2.y,
                                tempPoint1.x - 9, tempPoint1.y, color);
                        DrawLine(tempPoint2.x - 10, tempPoint2.y,
                                tempPoint1.x - 10, tempPoint1.y, color);

                    } else if (EPTType.eRightBoard == ePType
                            || EPTType.eOutBoard == ePType) {
                        DrawLine(tempPoint2.x + 1, tempPoint2.y,
                                tempPoint1.x + 1, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 2, tempPoint2.y,
                                tempPoint1.x + 2, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 3, tempPoint2.y,
                                tempPoint1.x + 3, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 4, tempPoint2.y,
                                tempPoint1.x + 4, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 5, tempPoint2.y,
                                tempPoint1.x + 5, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 6, tempPoint2.y,
                                tempPoint1.x + 6, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 7, tempPoint2.y,
                                tempPoint1.x + 7, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 8, tempPoint2.y,
                                tempPoint1.x + 8, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 9, tempPoint2.y,
                                tempPoint1.x + 9, tempPoint1.y, color);
                        DrawLine(tempPoint2.x + 10, tempPoint2.y,
                                tempPoint1.x + 10, tempPoint1.y, color);
                    }
                    DrawLine(tempPoint2.x, tempPoint2.y, tempPoint1.x,
                            tempPoint1.y, color);
                }
            }
        }
    }

    void InitCarInfo(int carType) {
        m_carType = carType;
        m_fD = (float) 0.0;
        m_fL = (float) 0.0;
        m_fW = (float) 0.0;
        m_fd = (float) 0.0;
        m_fAlpha = 0;
        m_nl = 0;

        m_arithmetic = EArithmetic.eArithmetic2;
        // //**************************************************************�������
        m_bgY1 = 500;
        m_bgY2 = 1000;
        m_bgY3 = 1500;

        m_nSrcy1 = g_CamaraInfo[carType].m_nSrcy1;
        m_nSrcy2 = g_CamaraInfo[carType].m_nSrcy2;
        m_srcy3 = g_CamaraInfo[carType].m_nSrcy3;

        m_nScrWidth = mLayout.getMeasuredWidth();// //1024;////1024 600
        m_nScrHeight = mLayout.getMeasuredHeight();// // 600;

		if(SystemInfo.getInstance().is2000x1200()
				|| SystemInfo.getInstance().is1920x1200()){
			m_nScrWidth = 2000;
			m_nScrHeight = 900;
		}else if(SystemInfo.getInstance().is1280x800()
				|| SystemInfo.getInstance().is720x1280()
				|| SystemInfo.getInstance().is800x1280()
				|| SystemInfo.getInstance().is1200x2000()
		){
			m_nScrHeight = 720;
		}

        m_nSamples = 200;
        m_fBGY = 2000;

        SetSafeWidth(0);
        SetL(g_sCarInfo[carType].m_L);
        SetW(g_sCarInfo[carType].m_W);
        Setd(g_sCarInfo[carType].m_d);
        SetD(g_sCarInfo[carType].m_D);

        SetSafeWidth(0);
        // //*********************************************************�������
        // end
    }

    // //���ú��־��복β�ľ���
    void SetD(float fD) {
        m_fD = fD;
    }

    // //����ǰ�������
    void SetL(float fL) {
        m_fL = fL;
    }

    // //���ú����᳤
    void SetW(float fW) {
        m_fW = fW;
    }

    // //��������ͷ��װλ��ƫ�복β�м����Ҳ�ľ���
    void Setd(float fd) {
        m_fd = fd;
    }

    // //������̥��ת��
    void SetTyreAlpha(float fAlpha) {
        m_fAlpha = fAlpha;
        m_arcAlpha = (float) (m_fAlpha * PI / 180);
    }

    int MapWheel2Tyre(float fAlpha) {
        /*
         * #if 0 int nStart = 0; int nEnd = 90; int midIndex; int preMidIndex;
         * int nFind = 0;
         *
         * while (1) { if (nStart > nEnd) { nFind = preMidIndex; break; }
         *
         * preMidIndex = midIndex; midIndex = (nStart+nEnd)/2; float fMid =
         * m_sArrayPT[m_carType][midIndex].y;
         *
         * if (fAlpha > fMid) { nStart = midIndex; } else if (fAlpha < fMid) {
         * nEnd = midIndex; } else { nFind = midIndex; } }
         *
         * return nFind; #endif
         */

        /* #if 1 */
        for (int i = 0; i < 90; i++) {
            if (fAlpha >= m_sArrayPT[m_carType][i].y
                    && fAlpha <= m_sArrayPT[m_carType][i + 1].y) {
                return (int) m_sArrayPT[m_carType][i].x;
            }
        }
        /* #endif */
        return 0;
    }

    public void SetAlpha(float fAlpha) {
        float fTyreAlpha = MapWheel2Tyre(fAlpha);
        SetTyreAlpha(fTyreAlpha);
    }

    public void Setl(int nl) {
        m_nl = nl;
    }

    public int Getl() {
        return m_nl;
    }

    void SetSamples(int nSamples) {
        m_nSamples = nSamples;
    }

    void SetCameraInstallHeight(float fHeight) {
        m_fH = fHeight;
    }

    void SetCameraMVAngle(int nAngle) {
        m_nSeta = nAngle;
        m_fSeta = (float) (nAngle * PI / 180);
    }

    void SetScreenWH(int nW, int nH) {
        m_nScrWidth = nW;
        m_nScrHeight = nH;
    }

    void SetCameraInfoEx(int m, int n) {
        m_nM = m;
        m_nN = n;
    }

    void SetCameraInfo(int nAngle, float fFocus, int m, int n) {
        m_ff = fFocus;
        m_nMaxAngle = nAngle;
        m_fU = (float) (2 * m_ff * Math.tan((PI * m_nMaxAngle / 2) / 180));
        m_fV = m_fU;

        m_nM = m;
        m_nN = n;
    }

    void SetBGY(float bgY) {
        m_fBGY = bgY;
    }

    ArrayList<Point> GetInboardWheelSrcPointSet() {
        return m_vecnScrInboard;
    }

    ArrayList<Point> GetOutboardWheelSrcPointSet() {
        return m_vecnScrOutboard;
    }

    ArrayList<Point> GetRightWheelSrcPointSet() {
        return m_vecnScrRight;
    }

    ArrayList<Point> GetLeftWheelSrcPointSet() {
        return m_vecnScrLeft;
    }

    void SetSafeWidth(int nSafeWidth) {
        m_fW += (2 * nSafeWidth);
    }

    float GetYTFromYS(float y) {
        return (y - m_nScrHeight / 2) * m_nN / (m_nScrHeight * m_nM);
    }

    Boolean CalibrateCamera(float y1, float Y1_S, float y2, float Y2_S,
                            float y3, float Y3_S) {
        Boolean bRet = true;

        float Y1_T = GetYTFromYS(Y1_S);
        float Y2_T = GetYTFromYS(Y2_S);
        float Y3_T = GetYTFromYS(Y3_S);

        float A1 = y1 - y2;
        float B1 = Y1_T * y1 - Y2_T * y2;
        float C1 = Y1_T - Y2_T;

        float A2 = y1 - y3;
        float B2 = Y1_T * y1 - Y3_T * y3;
        float C2 = Y1_T - Y3_T;

        float A3 = y2 - y3;
        float B3 = Y2_T * y2 - Y3_T * y3;
        float C3 = Y2_T - Y3_T;

        float D = (A2 * C1 - A1 * C2) / (A1 * B2 - A2 * B1);
        float E = -(B1 * D + C1) / A1;

		float factor = (y3 * E + Y3_T * y3 * D + Y3_T) / (D * E);
		if (factor > 0) {
			m_fH = (float) Math.sqrt(factor);
		} else {
			return false;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {
			m_fH = m_fH * 2;
		}
		m_paramk = E * m_fH;
		m_paraml = D * m_fH;

        return bRet;
    }

    Boolean CalibrateCamera(float y1, float Y1_S, float y2, float Y2_S) {
        Boolean bRet = true;

        float Y1_T = GetYTFromYS(Y1_S);
        float Y2_T = GetYTFromYS(Y2_S);

        float a = (Y1_T * y1 - Y2_T * y2) * m_fH;
        float b = (Y1_T - Y2_T) * (m_fH * m_fH - y1 * y2);
        float c = Y2_T * y1 - Y1_T * y2;

        m_paraml = (float) ((-b - Math.sqrt(b * b - 4 * a * c)) / (2 * a));
        m_paramk = Y1_T * (m_fH + y1 * m_paraml) / (m_fH * m_paraml - y1);

        return bRet;
    }

    Boolean ComputeBackCarLine() {
        ComputeLeftRightWheelBGPointSet();
        MapLeftRightWheelBGPT2Src();
        return true;
    }

    Boolean ComputeDynamicCurve() {
        ComputeInOutWheelBGPointSet();
        MapInOutWheelBGPT2Src();
        return true;
    }

    // X_left = -d - W/2
    // X_right = W/2 - d;

    int MARK_NUM = 5;
    static int s_ptYMark[] = {300, 600, 1000, 2000, 3000};

    void ComputeLeftRightWheelBGPointSet() {
        m_vecfBGLeft.clear();
        m_vecfBGRight.clear();

        for (int i = 0; i < MARK_NUM; i++) {
            HCFPoint pt = new HCFPoint(0, 0);
            HCFPoint pt1 = new HCFPoint(0, 0);
            pt.y = s_ptYMark[i];
            pt.x = -m_fd - m_fW / 2;
            m_vecfBGLeft.add(pt);

            pt1.x = m_fW / 2 - m_fd;
            pt1.y = pt.y;
            m_vecfBGRight.add(pt1);
        }

        for (int i = 0; i < m_nSamples; i++) {
            HCFPoint pt = new HCFPoint(0, 0);
            HCFPoint pt1 = new HCFPoint(0, 0);

            pt.y = m_fBGY * i / m_nSamples;
            pt.x = -m_fd - m_fW / 2;
            m_vecfBGLeft.add(pt);

            pt1.x = m_fW / 2 - m_fd;
            pt1.y = pt.y;
            m_vecfBGRight.add(pt1);
        }
    }

    void ComputeInOutWheelBGPointSet() {
        m_vecfBGOutboard.clear();
        m_vecfBGInboard.clear();

        float fOutboardR = (float) (m_fL * 1.0 / Math.tan(m_arcAlpha) + m_fW / 2);
        for (int i = 0; i < m_nSamples; i++) {
            HCFPoint pt = new HCFPoint(0, 0);
            pt.y = m_fBGY * i / m_nSamples;
            pt.x = GetCurveBGXByY(pt.y, fOutboardR, m_nl);

            m_vecfBGOutboard.add(pt);
        }

        float fInboardR = (float) (m_fL * 1.0 / Math.tan(m_arcAlpha) - m_fW / 2);
        for (int i = 0; i < m_nSamples; i++) {
            HCFPoint pt = new HCFPoint(0, 0);
            pt.y = m_fBGY * i / m_nSamples;
            pt.x = GetCurveBGXByY(pt.y, fInboardR, m_nl);

            m_vecfBGInboard.add(pt);
        }
    }

    void SetArithmetic(EArithmetic arithmetic) {
        m_arithmetic = arithmetic;
    }

    Point MapBGPT2SrcPT(float fBGX, float fBGY) {
        Point pt = new Point();

        switch (m_arithmetic) {
            case eArithmetic1: {
                /************************************************************************/
                // //Y = q*m*f*Math.tan(seta-beta)/(u*n) + q/2
                /*
                 * X = pf*cos(beta)*x/((u*h)*cos(seta-beta)�� + p/2 p*qΪ��Ļ�ֱ���
                 * seta:����ͷ�������봹ֱ�ߵļн� beta:y/h h:����ͷ��װ�߶� fΪ����ͷ����
                 * �����㷨ֱ��Ԥ����ܲ���ȷ������
                 */

                float fBeta = (float) Math.atan(fBGY / m_fH);
                pt.y = (int) (m_nScrHeight * m_nM * m_ff
                        * Math.tan(m_fSeta - fBeta) / (m_fU * m_nN) + m_nScrHeight / 2);
                pt.x = (int) (m_nScrWidth * m_ff * Math.cos(fBeta) * fBGX
                        / (m_fU * m_fH * Math.cos(m_fSeta - fBeta)) + m_nScrWidth / 2);
            }
            break;
            case eArithmetic2:
            case eArithmetic3: {
                // //************************************************************************////
                /*
                 * #if 0 float t = ((m_fH*m_paraml-fBGY)/(m_fH+m_paraml*fBGY));
                 * float Y_T = m_paramk*t; float cos_beta = (float)
                 * (fBGY/Math.sqrt(m_fH*m_fH+fBGY*fBGY)); float sin_seta_beta =
                 * (float) (t/Math.sqrt(1+t*t)); //// float X_T =
                 * fBGX*Y_T*fBGY*sqrt(1+t*t)/(m_fH*(t*sqrt(m_fH*m_fH + fBGY*fBGY)));
                 * float X_T = Y_T*cos_beta*fBGX/(m_fH*sin_seta_beta);
                 *
                 * pt.y = (int) (m_nScrHeight*m_nM*Y_T/m_nN + m_nScrHeight/2); pt.x
                 * = (int) (m_nScrWidth*X_T+m_nScrWidth/2); #endif
                 */

                float t = ((m_fH * m_paraml - fBGY) / (m_fH + m_paraml * fBGY));
                float fDeta, fBeta;
                fBeta = (float) Math.atan(fBGY / m_fH);
                fDeta = (float) Math.atan(t);

				float Y_T = m_paramk * t;
				pt.y = (int) (m_nScrHeight * m_nM * Y_T / m_nN + m_nScrHeight / 2);
				float X_T = (float) (Y_T * Math.cos(fBeta) * fBGX / (m_fH * Math
						.sin(fDeta)));
				pt.x = (int) (m_nScrWidth * X_T + m_nScrWidth / 2);
			}
			break;
		}

		//int valueY = Settings.System.getInt(CanApp.GetInstance().getContentResolver(),"TrajectoryCtrl_Y",0);
		//int valueX = Settings.System.getInt(CanApp.GetInstance().getContentResolver(),"TrajectoryCtrl_X",0);

		if (SystemInfo.getInstance().is1280X720()
				|| SystemInfo.getInstance().is1600x720()
				|| SystemInfo.getInstance().is1920x720()
				|| SystemInfo.getInstance().is1560x720()
				|| SystemInfo.getInstance().is1920x1200()
				|| SystemInfo.getInstance().is1280x800()
				|| SystemInfo.getInstance().is1360x800()
		) {
			pt.y = pt.y + 70;
		}
		if (SystemInfo.getInstance().is1280X720()){
			if (Util.getProp("persist.sys.etheme_god","").equals("400") && Util.getProp("persist.sys.etheme_sub","").equals("34")){
				pt.y = pt.y - 70;
			}
		}
		if(SystemInfo.getInstance().is1920x1200()){
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {
				pt.x = pt.x - 100;
				pt.y = pt.y + 100;
			}else {
				pt.x = pt.x - 80;
				pt.y = pt.y + 300;
			}
		}
		if(SystemInfo.getInstance().is960x360()){
			pt.y = pt.y - 50;
		}
		if(SystemInfo.getInstance().is2000x1200()){
			pt.y = pt.y + 300;
		}
		if(SystemInfo.getInstance().is720x1280()){
			pt.x = pt.x - 20;
		}
		if(SystemInfo.getInstance().is800x1280()){
			pt.y = pt.y + 100;
		}
		return pt;
	}

    void MapLeftRightWheelBGPT2Src() {
        m_vecnScrLeft.clear();
        m_vecnScrRight.clear();

        Point pt;
        HCFPoint tempPoint = m_vecfBGRight.get(0);
        Iterator<HCFPoint> it;
        Boolean a = false;
        for (it = m_vecfBGRight.iterator(); it.hasNext(); tempPoint = it.next()) {

            pt = MapBGPT2SrcPT(tempPoint.x, tempPoint.y);
            m_vecnScrRight.add(pt);
        }
        tempPoint = m_vecfBGLeft.get(0);
        for (it = m_vecfBGLeft.iterator(); it.hasNext(); tempPoint = it.next()) {

            pt = MapBGPT2SrcPT(tempPoint.x, tempPoint.y);
            m_vecnScrLeft.add(pt);
        }
    }

	void InitDynamicCurve() {
		// //SetArithmetic(EArithmetic.eArithmetic1);
		if (EArithmetic.eArithmetic1 == m_arithmetic) {
			SetCameraInfo(130, 80, 720, 480);
			SetCameraInstallHeight(1000);
			SetCameraMVAngle(40);
		} else if (EArithmetic.eArithmetic2 == m_arithmetic) {
			// // m_pDynamicCurveAdapter->SetCameraInfoEx(720, 480);
			// // m_pDynamicCurveAdapter->SetCameraInfoEx(682, 504);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H) {
				SetCameraInfoEx(700, 420);
			}else {
				SetCameraInfoEx(648, 488);
			}
			// //
			// m_pDynamicCurveAdapter->SetCameraInfoEx(m_sArray[m_cameraPixel].x,
			// m_sArray[m_cameraPixel].y);
		} else {
			SetCameraInfoEx(720, 480);
			SetCameraInstallHeight(1000);
		}
		CalibrateCamera_pre();
	}

    Boolean CalibrateCamera_pre() {
        if (EArithmetic.eArithmetic2 == m_arithmetic) {
            return CalibrateCamera(m_bgY1, m_nSrcy1, m_bgY2, m_nSrcy2, m_bgY3, m_srcy3);
        } else {
            return CalibrateCamera(m_bgY1, m_nSrcy1, m_bgY2, m_nSrcy2);
        }
    }

    void MapInOutWheelBGPT2Src() {
        m_vecnScrOutboard.clear();
        m_vecnScrInboard.clear();

        Point pt;
        Iterator<HCFPoint> it;
        HCFPoint tempPoint = m_vecfBGInboard.get(0);
        for (it = m_vecfBGInboard.iterator(); it.hasNext(); tempPoint = it.next()) {
            pt = MapBGPT2SrcPT(tempPoint.x, tempPoint.y);
            m_vecnScrInboard.add(pt);
        }
        tempPoint = m_vecfBGOutboard.get(0);
        for (it = m_vecfBGOutboard.iterator(); it.hasNext(); tempPoint = it.next()) {
            pt = MapBGPT2SrcPT(tempPoint.x, tempPoint.y);
            m_vecnScrOutboard.add(pt);
        }
    }

    float GetCurveBGXByY(float fY, float fR, int nl) {
        if (1 == nl) {
            return (float) (Math.sqrt(Math.pow(fR, 2) - Math.pow(fY + m_fD, 2))
                    - m_fd - m_fL * 1.0 / Math.tan(m_arcAlpha));
        } else {
            return (float) (-Math
                    .sqrt(Math.pow(fR, 2) - Math.pow(fY + m_fD, 2)) - m_fd + m_fL
                    * 1.0 / Math.tan(m_arcAlpha));
        }
    }

    private RadarOnClick mRadarOnClick = null;

    public interface RadarOnClick {
        public void OnClick(View v, int value, boolean fromUser);
    }

    public void setRadarOnClick(RadarOnClick radarOnClick) {
        mRadarOnClick = radarOnClick;
    }

    private RadarUpdateAndInit mRadarUpdateAndInit = null;

    public interface RadarUpdateAndInit {
        public void update();

        public void initView();

        public void initView(View layout, Context context);
    }

    public void setRadarUpdate(RadarUpdateAndInit radarUpdate) {
        mRadarUpdateAndInit = radarUpdate;
    }

    private RadarOnTouch mRadarOnTouch = null;

    public interface RadarOnTouch {
        public void OnTouch(View v, MotionEvent event);
    }

    public void setRadarOnTouch(RadarOnTouch radarOnTouch) {
        mRadarOnTouch = radarOnTouch;
    }

    public void setMisRardar_16(boolean misRardar_16) {
        Log.i(TAG, " setMisRardar_16 = " + misRardar_16);
        this.misRardar_16 = misRardar_16;
        clearData();
        RadarView mRadarview = (RadarView) mLayout.findViewById(R.id.radarview);
        mRadarview.initRadar();
    }

    public View getLayout() {
        return mLayout;
    }

    public void RefreshWithoutTimeout() {
        if (!mIsVedioSet) {
            super.RefreshWithoutTimeout();
        }
    }

    public void RefreshWithoutTimeoutEx() {
        if (!mIsVedioSet) {
            super.RefreshWithoutTimeoutEx();
        }
    }

    public void RefreshUpdata() {
        if (SystemInfo.getInstance().hasAVM()) {
            return;
        }
        if (!mIsVedioSet) {
            super.RefreshUpdata();
        }
    }

    public void setIsSetVedio(boolean set) {
        mIsVedioSet = set;
    }


}
