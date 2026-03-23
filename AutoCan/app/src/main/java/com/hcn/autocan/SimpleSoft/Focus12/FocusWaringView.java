package com.hcn.autocan.SimpleSoft.Focus12;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.View.CanWindowBase;
import com.hcn.autocan.R;
import com.hcn.util.Util;

public class FocusWaringView extends CanWindowBase {

	private CanbusData_Focus mdata = null;
	private Context mContext = null;
	private ImageView IvColor;
	private TextView Tv_warn;

	public FocusWaringView(Context context, int resource, CanbusData_Focus data) {
		super();
		mContext = context;
		mdata = data;
		SetLayout(resource, Gravity.CENTER, 0, LayoutParams.TYPE_PHONE, false);

		IvColor = (ImageView) mLayout.findViewById(R.id.img_color);
		Tv_warn = (TextView) mLayout.findViewById(R.id.tv_warn);
	}

	public void setColor(int colorID) {
		if (colorID != 0) {
			IvColor.setImageResource(colorID);
			IvColor.setVisibility(View.VISIBLE);
		} else {
			IvColor.setVisibility(View.INVISIBLE);
		}
	}

	public void setWarningInfo(int stringID, int imgID) {
		if (imgID == 0x00) {
			Tv_warn.setCompoundDrawablesWithIntrinsicBounds(null, null, null,
					null);
			Tv_warn.setText(stringID);
		} else {
			Tv_warn.setText(stringID);
			Drawable top = mContext.getResources().getDrawable(imgID);
			Tv_warn.setCompoundDrawablesWithIntrinsicBounds(null, top, null,
					null);
		}
	}

	public void setBit(byte index, byte bit, byte val) {
		if (val == 0x00) {
			switch (bit) {
			case 0x00:
				mdata.mWarnArrayBackUp[index] &= 0xFE;
				break;
			case 0x01:
				mdata.mWarnArrayBackUp[index] &= 0xFD;
				break;
			case 0x02:
				mdata.mWarnArrayBackUp[index] &= 0xFB;
				break;
			case 0x03:
				mdata.mWarnArrayBackUp[index] &= 0xF7;
				break;
			case 0x04:
				mdata.mWarnArrayBackUp[index] &= 0xEF;
				break;
			case 0x05:
				mdata.mWarnArrayBackUp[index] &= 0xDF;
				break;
			case 0x06:
				mdata.mWarnArrayBackUp[index] &= 0xBF;
				break;
			case 0x07:
				mdata.mWarnArrayBackUp[index] &= 0x7F;
				break;

			default:
				break;
			}
		} else if (val == 0x01) {
			switch (bit) {
			case 0x00:
				mdata.mWarnArrayBackUp[index]|= 0x01;
				break;
			case 0x01:
				mdata.mWarnArrayBackUp[index]|= 0x02;
				break;
			case 0x02:
				mdata.mWarnArrayBackUp[index]|= 0x04;
				break;
			case 0x03:
				mdata.mWarnArrayBackUp[index]|= 0x08;
				break;
			case 0x04:
				mdata.mWarnArrayBackUp[index]|= 0x10;
				break;
			case 0x05:
				mdata.mWarnArrayBackUp[index]|= 0x20;
				break;
			case 0x06:
				mdata.mWarnArrayBackUp[index]|= 0x40;
				break;
			case 0x07:
				mdata.mWarnArrayBackUp[index]|= 0x80;
				break;
			default:
				break;
			}
		}
	}

	@Override
	protected void Update() {
		// TODO Auto-generated method stub
		if (Util.getData(mdata.mWarnArray[0], 1) == 1) {// 变速箱过热请安全停车
			if (Util.getData(mdata.mWarnArrayBackUp[0], 1) != 1) {
				setBit((byte)0,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning0_1,
						R.drawable.ford_w_gear_box);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)0,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 2) != 1) {// 变速箱故障请立即检修
				setBit((byte)0,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning0_2,
						R.drawable.ford_warn_gear_box_fix);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)0,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 3) != 1) {// 引擎故障请立即检修
				setBit((byte)0,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning0_3,
						R.drawable.ford_warn_gear_box_fix);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)0,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 4) != 1) {// 柴油滤清器阻塞，请参考用户手册
				setBit((byte)0,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning0_4,
						R.drawable.ford_warn_oil_filter);
				setColor(0);
			}
		} else {
			setBit((byte)0,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 5) != 1) {// 引擎机油需要更换请检修
				setBit((byte)0,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning0_5,
						R.drawable.ford_warn_engine_oil_ch);
				setColor(0);
			}
		} else {
			setBit((byte)0,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 6) != 1) {// 引擎机油油量低轻安全停车
				setBit((byte)0,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning0_6,
						R.drawable.ford_w_oil_low);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)0,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[0], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[0], 7) != 1) {// 坡道起步辅助不可用
				setBit((byte)0,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning0_7,
						R.drawable.ford_w_has_invalue);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)0,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 0) != 1) {// 安全气囊故障请检修
				setBit((byte)1,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning1_0,
						R.drawable.ford_w_air_p_trouble);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)1,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 1) != 1) {// 刹车系统故障轻安全停车
				setBit((byte)1,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning1_1,
						R.drawable.ford_w_hand_break);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)1,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 2) != 1) {// 刹车油油量低请立即检修
				setBit((byte)1,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning1_2,
						R.drawable.ford_w_brake_trouble);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)1,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 3) != 1) {// ABS故障请立即检修
				setBit((byte)1,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning1_3,
						R.drawable.ford_w_abs_err);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)1,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 4) != 1) {// ESP关闭
				setBit((byte)1,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning1_4,
						R.drawable.ford_w_car_off);
				setColor(0);
			}
		} else {
			setBit((byte)1,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 5) != 1) {// ESP关闭
				setBit((byte)1,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning1_5,
						R.drawable.ford_w_car_off);
				setColor(0);
			}
		} else {
			setBit((byte)1,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[1], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[1], 6) != 1) {// 助力转向故障请立即检修
				setBit((byte)1,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning1_6,
						R.drawable.ford_w_steer_err);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)1,(byte)6,(byte)0);
		}
		// if (Util.getData(mdata.mWarnArray[1],7)==1) {//无
		// }else {
		// }

		if (Util.getData(mdata.mWarnArray[2], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 0) != 1) {// 后备箱未关好
				setBit((byte)2,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning2_0,
						R.drawable.ford_w_rear_door_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[2], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 1) != 1) {// 引擎盖未关好
				setBit((byte)2,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning2_1,
						R.drawable.ford_w_engine_door_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[2], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 2) != 1) {// 后排右侧车门未关好
				setBit((byte)2,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning2_2,
						R.drawable.ford_w_rear_rl_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[2], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 3) != 1) {// 后排左侧车门未关好
				setBit((byte)2,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning2_3,
						R.drawable.ford_w_rear_rl_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[2], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 4) != 1) {// 副驾驶座车门未关好
				setBit((byte)2,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning2_4,
						R.drawable.ford_w_front_rl_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[2], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 5) != 1) {// 驾驶座车门未关好
				setBit((byte)2,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning2_5,
						R.drawable.ford_w_front_rl_open);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)2,(byte)5,(byte)0);
		}
		// if (Util.getData(mdata.mWarnArray[2],6)==1) {//无
		// }else {
		// }

		if (Util.getData(mdata.mWarnArray[2], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[2], 7) != 1) {// 自动启停
																	// 启动引擎
				setBit((byte)2,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning2_4,
						R.drawable.ford_w_auto_start_err);
				setColor(0);
			}
		} else {
			setBit((byte)2,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 0) != 1) {// 左转提示灯故障更换灯泡
				setBit((byte)3,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning3_0,
						R.drawable.ford_w_light_err);
				setColor(0);
			}
		} else {
			setBit((byte)3,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 1) != 1) {// 左转提示灯故障更换灯泡
				setBit((byte)3,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning3_1,
						R.drawable.ford_w_light_err);
				setColor(0);
			}
		} else {
			setBit((byte)3,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 2) != 1) {// 引擎盖未关好
				setBit((byte)3,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning2_1,
						R.drawable.ford_w_engine_door_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 3) != 1) {// 后备箱未关好
				setBit((byte)3,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning2_0,
						R.drawable.ford_w_rear_door_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 4) != 1) {// 后排右侧车门未关好
				setBit((byte)3,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning2_2,
						R.drawable.ford_w_rear_rl_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 5) != 1) {// 后排左侧车门未关好
				setBit((byte)3,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning2_3,
						R.drawable.ford_w_rear_rl_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 6) != 1) {// 副驾驶座车门未关好
				setBit((byte)3,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning2_4,
						R.drawable.ford_w_front_rl_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[3], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[3], 7) != 1) {// 驾驶座车门未关好
				setBit((byte)3,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning2_5,
						R.drawable.ford_w_front_rl_open);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)3,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 0) != 1) {// 踩离合器启动
				setBit((byte)4,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning4_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)4,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 1) != 1) {// 踩刹车启动
				setBit((byte)4,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning4_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)4,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 2) != 1) {// 钥匙电池电量低更换电池
				setBit((byte)4,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning4_2, R.drawable.ford_w_key);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)4,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 3) != 1) {// 自动启停
																	// 请踩踏板启动引擎
				setBit((byte)4,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning4_3,
						R.drawable.ford_w_auto_start_err);
				setColor(0);
			}
		} else {
			setBit((byte)4,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 4) != 1) {// 防盗系统故障请检修
				setBit((byte)4,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning4_4,
						R.drawable.ford_w_anti_theft);
				setColor(0);
			}
		} else {
			setBit((byte)4,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 5) != 1) {// 防盗系统故障请检修
				setBit((byte)4,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning4_5,
						R.drawable.ford_w_anti_theft);
				setColor(0);
			}
		} else {
			setBit((byte)4,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 6) != 1) {// 内部扫描已取消
				setBit((byte)4,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning4_6, 0);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)4,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[4], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[4], 7) != 1) {// 自动雨刷灯故障请检修
				setBit((byte)4,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning4_7, 0);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)4,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 0) != 1) {// 自动启停
																	// 请手动启动引擎
				setBit((byte)5,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning5_0,
						R.drawable.ford_w_auto_start_err);
				setColor(0);
			}
		} else {
			setBit((byte)5,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 1) != 1) {// 关闭后备箱或使用备用钥匙
				setBit((byte)5,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning5_1, R.drawable.ford_w_key);
				setColor(0);
			}
		} else {
			setBit((byte)5,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 2) != 1) {// 转向锁已启用请转动方向盘
				setBit((byte)5,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning5_2,
						R.drawable.ford_w_lock_steer);
				setColor(0);
			}
		} else {
			setBit((byte)5,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 3) != 1) {// 转向锁故障请安全停车
				setBit((byte)5,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning5_3,
						R.drawable.ford_w_steer_err);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)5,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 4) != 1) {// 转向锁故障请立即检修
				setBit((byte)5,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning5_4,
						R.drawable.ford_w_steer_err);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)5,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 5) != 1) {// 钥匙不在车内
				setBit((byte)5,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning5_5, R.drawable.ford_w_key);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)5,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 6) != 1) {// 未发现钥匙
				setBit((byte)5,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning5_6, R.drawable.ford_w_key);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)5,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[5], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[5], 7) != 1) {// 按POWER键关闭引擎
				setBit((byte)5,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning5_7,
						R.drawable.ford_w_power_key);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)5,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 0) != 1) {// 车门未关好请踩刹车减速
				setBit((byte)6,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning6_0, 0);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 1) != 1) {// 选择空挡启动
				setBit((byte)6,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning6_1,
						R.drawable.ford_w_n_gear);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 2) != 1) {// 踩刹车启动
				setBit((byte)6,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning4_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 3) != 1) {// 自动启停
																	// 选择空挡
				setBit((byte)6,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning6_3,
						R.drawable.ford_w_auto_start_err);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 4) != 1) {// 选择空挡或P档启动
				setBit((byte)6,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning6_4, 0);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 5) != 1) {// 变速箱不在P档请选择P档
				setBit((byte)6,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning6_5,
						R.drawable.ford_w_p_gear);
				setColor(0);
			}
		} else {
			setBit((byte)6,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 6) != 1) {// 自动启停
																	// 关闭点火开关
				setBit((byte)6,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning6_6,
						R.drawable.ford_w_auto_start_err);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)6,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[6], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[6], 7) != 1) {// 引擎防盗锁故障请立即检修
				setBit((byte)6,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning6_7,
						R.drawable.ford_w_lock_car);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)6,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 0) != 1) {// 防盗系统已启动请检查车辆
				setBit((byte)7,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning7_0,
						R.drawable.ford_w_anti_theft);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)7,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 1) != 1) {// 防盗系统已启动请检查车辆
				setBit((byte)7,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning7_0,
						R.drawable.ford_w_anti_theft);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)7,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 2) != 1) {// 防盗系统已启动请检查车辆
				setBit((byte)7,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning7_0,
						R.drawable.ford_w_anti_theft);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)7,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 3) != 1) {// 防盗系统已启动请检查车辆
				setBit((byte)7,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning7_0,
						R.drawable.ford_w_anti_theft);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)7,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 4) != 1) {// 变速箱温度高请停车或加速
				setBit((byte)7,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning7_4,
						R.drawable.ford_w_gear_box);
				setColor(0);
			}
		} else {
			setBit((byte)7,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 5) != 1) {// 变速箱温度高请停车或加速
				setBit((byte)7,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning7_4,
						R.drawable.ford_w_gear_box);
				setColor(0);
			}
		} else {
			setBit((byte)7,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 6) != 1) {// 变速箱准备就绪
				setBit((byte)7,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning7_6,
						R.drawable.ford_w_gear_box);
				setColor(0);
			}
		} else {
			setBit((byte)7,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[7], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[7], 7) != 1) {// 变速箱温度高请等候4分钟
				setBit((byte)7,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning7_7,
						R.drawable.ford_w_gear_box);
				setColor(0);
			}
		} else {
			setBit((byte)7,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 0) != 1) {// 踩刹车和离合器启动
				setBit((byte)8,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning8_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)8,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 1) != 1) {// 踩刹车启动
				setBit((byte)8,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning4_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)8,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 2) != 1) {// 踩离合器启动
				setBit((byte)8,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning4_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)8,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 3) != 1) {// 城市安全系统自动刹车
				setBit((byte)8,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning8_3, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)8,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 4) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 4) != 1) {// 城市安全系统不可用
				setBit((byte)8,(byte)4,(byte)1);
				setWarningInfo(R.string.FordWarning8_4, R.drawable.ford_w_info);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)8,(byte)4,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 5) != 1) {// 城市安全系统感应器阻塞请清理镜头
				setBit((byte)8,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning8_5, R.drawable.ford_w_info);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)8,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 6) != 1) {// 请检查轮胎压力
				setBit((byte)8,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning8_6, R.drawable.ford_w_tire);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)8,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[8], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[8], 7) != 1) {// 轮胎压力系统故障请检修
				setBit((byte)8,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning8_7, R.drawable.ford_w_tire);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)8,(byte)7,(byte)0);
		}

		// if (Util.getData(mdata.mWarnArray[9],0)==1) {//引擎运转中
		// }else {
		// }

		if (Util.getData(mdata.mWarnArray[9], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[9], 1) != 1) {// MyKey已启用轻安全驾驶
				setBit((byte)9,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning9_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)9,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[9], 2) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[9], 2) != 1) {// MyKey限速至160KM/H
				setBit((byte)9,(byte)2,(byte)1);
				setWarningInfo(R.string.FordWarning9_2, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)9,(byte)2,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[9], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[9], 3) != 1) {// MyKey车速已达最高车速
				setBit((byte)9,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning9_3, R.drawable.ford_w_info);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)9,(byte)3,(byte)0);
		}
		// if (Util.getData(mdata.mWarnArray[9],4)==1) {//无
		// }else {
		// }
		// if (Util.getData(mdata.mWarnArray[9],5)==1) {//无
		// }else {
		// }
		// if (Util.getData(mdata.mWarnArray[9],6)==1) {//无
		// }else {
		// }
		// if (Util.getData(mdata.mWarnArray[9],7)==1) {//无
		// }else {
		// }

		if (Util.getData(mdata.mWarnArray[10], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[10], 0) != 1) {// MyKey注意车速
																	// 轻安全驾驶
				setBit((byte)10,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning10_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)10,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[11], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[11], 0) != 1) {// MyKey泊车辅助不能解除
				setBit((byte)11,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning11_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit(mdata.mWarnArrayBackUp[11],(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[11], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[11], 1) != 1) {// MyKey电子稳定控制不能解除
				setBit((byte)11,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning11_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)11,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[12], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[12], 0) != 1) {// 踩刹车解锁变速杆
				setBit((byte)12,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning12_0, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)12,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[12], 1) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[12], 1) != 1) {// 启动 时间超时
				setBit((byte)12,(byte)1,(byte)1);
				setWarningInfo(R.string.FordWarning12_1, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)12,(byte)1,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[13], 3) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[13], 3) != 1) {// 请检查胎压
				setBit((byte)13,(byte)3,(byte)1);
				setWarningInfo(R.string.FordWarning8_6, R.drawable.ford_w_tire);
				setColor(0);
			}
		} else {
			setBit((byte)13,(byte)3,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[13], 6) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[13], 6) != 1) {// 变速箱不在P档
				setBit((byte)13,(byte)6,(byte)1);
				setWarningInfo(R.string.FordWarning13_6, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)13,(byte)6,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[13], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[13], 7) != 1) {// 变速杆已解锁
				setBit((byte)13,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning13_7, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)13,(byte)7,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[14], 0) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[14], 0) != 1) {// 手刹未松
				setBit((byte)14,(byte)0,(byte)1);
				setWarningInfo(R.string.FordWarning14_0, R.drawable.ford_w_info);
				setColor(R.drawable.ford_warn_yellow);
			}
		} else {
			setBit((byte)14,(byte)0,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[15], 5) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[15], 5) != 1) {// MyKey车速接近最高车速
				setBit((byte)15,(byte)5,(byte)1);
				setWarningInfo(R.string.FordWarning15_5, R.drawable.ford_w_info);
				setColor(0);
			}
		} else {
			setBit((byte)15,(byte)5,(byte)0);
		}
		if (Util.getData(mdata.mWarnArray[15], 7) == 1) {
			if (Util.getData(mdata.mWarnArrayBackUp[15], 7) != 1) {// 手刹未松（红）
				setBit((byte)15,(byte)7,(byte)1);
				setWarningInfo(R.string.FordWarning15_7, R.drawable.ford_w_info);
				setColor(R.drawable.ford_warn_red);
			}
		} else {
			setBit((byte)15,(byte)7,(byte)0);
		}
	}
}
