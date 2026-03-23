package com.hcn.autocan.View;

import java.util.ArrayList;
import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff.Mode;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.util.HCNConstants;
import com.hcn.util.SystemInfo;

@SuppressLint("DrawAllocation")
public class RadarView extends View {
	private static final String TAG = "Can_RadarView";
	private float[][][] mXY = {
			{{-2  ,61},{7  ,64},{14 ,67},{21 ,71},{29 ,75},{37 ,77},{44 ,81},{52 ,84},{59 ,88}},
			{{8 ,44},{15 ,49},{21 ,54},{29 ,58},{36 ,63},{42 ,67},{49 ,72},{56 ,76},{63 ,82}},
			{{21 , 30},{26 ,35},{32 ,41},{38 ,47},{44 ,53},{50 ,59},{56 ,64},{62 ,71},{68 ,76}},
			{{38,16},{43 ,23},{47 ,30},{51 ,37},{56 ,44},{61 ,51},{65 ,58},{69 ,65},{74 ,72}},
			{{57 ,7},{60 ,15},{63 ,23},{65 ,30},{68 ,38},{71 ,46},{74 ,54},{77 ,62},{80 ,69}},
			{{75, 2},{78,10},{79,18},{80,26},{82,35},{83,43},{85,51},{86,59},{87,68}},
			{{95, 0},{95,9},{95,18},{95,25},{95,34},{95,42},{95,50},{95,59},{95,68}},
			{{116,2},{114,10},{112,18},{110,27},{109,34},{107,43},{106,51},{105,59},{103,67}},
			{{132,8},{130,15},{127,23},{124,30},{121,39},{118,46},{115,54},{113,61},{110,70}},
			{{153,17},{149,24},{143,30},{139,38},{134,44},{129,51},{125,58},{121,65},{115,72}},
			{{169,30},{163,35},{157,41},{151,47},{145,53},{139,58},{133,64},{127,70},{120,78}},
			{{180,44},{174,48},{167,53},{159,57},{153,62},{146,67},{140,72},{133,77},{126,81}},
			{{190,61},{182,64},{175,67},{167,71},{159,75},{152,77},{144,80},{136,84},{131,88}}
			};
	/**
	 * 根据图片进行描点。然后根据path 裁剪。以下是根据mXY 乘以对应1280x720 放大后图片的尺寸倍数。注意：放大的倍数要以实际图片放大缩写多少来计算。
	 * 长：1.247  宽:1.236
	 */
	private float x_1280=1.247f;
	private float y_1280=1.236f;

	private float[][][] mXY_1280 = {
			{{ -2*x_1280  ,61*y_1280},{7*x_1280  ,64*y_1280},{14*x_1280 ,67*y_1280},{21*x_1280 ,71*y_1280},{29*x_1280 ,75*y_1280},{37*x_1280 ,77*y_1280},{44*x_1280 ,81*y_1280},{52*x_1280 ,84*y_1280},{59*x_1280 ,88*y_1280}},
			{{8*x_1280 ,44*y_1280},{15*x_1280 ,49*y_1280},{21*x_1280 ,54*y_1280},{29*x_1280 ,58*y_1280},{36*x_1280 ,63*y_1280},{42*x_1280 ,67*y_1280},{49*x_1280 ,72*y_1280},{56*x_1280 ,76*y_1280},{63*x_1280 ,82*y_1280}},
			{{21*x_1280 , 30*y_1280},{26*x_1280 ,35*y_1280},{32*x_1280 ,41*y_1280},{38*x_1280 ,47*y_1280},{44*x_1280 ,53*y_1280},{50*x_1280 ,59*y_1280},{56*x_1280 ,64*y_1280},{62*x_1280 ,71*y_1280},{68*x_1280 ,76*y_1280}},
			{{38*x_1280,16*y_1280},{43*x_1280 ,23*y_1280},{47*x_1280 ,30*y_1280},{51*x_1280 ,37*y_1280},{56*x_1280 ,44*y_1280},{61*x_1280 ,51*y_1280},{65*x_1280 ,58*y_1280},{69*x_1280 ,65*y_1280},{74*x_1280 ,72*y_1280}},
			{{57*x_1280 ,7*y_1280},{60*x_1280 ,15*y_1280},{63*x_1280 ,23*y_1280},{65*x_1280 ,30*y_1280},{68*x_1280 ,38*y_1280},{71*x_1280 ,46*y_1280},{74*x_1280 ,54*y_1280},{77*x_1280 ,62*y_1280},{80*x_1280 ,69*y_1280}},
			{{75*x_1280, 2*y_1280},{78*x_1280,10*y_1280},{79*x_1280,18*y_1280},{80*x_1280,26*y_1280},{82*x_1280,35*y_1280},{83*x_1280,43*y_1280},{85*x_1280,51*y_1280},{86*x_1280,59*y_1280},{87*x_1280,68*y_1280}},
			{{95*x_1280, 0*y_1280},{95*x_1280,9*y_1280},{95*x_1280,18*y_1280},{95*x_1280,25*y_1280},{95*x_1280,34*y_1280},{95*x_1280,42*y_1280},{95*x_1280,50*y_1280},{95*x_1280,59*y_1280},{95*x_1280,68*y_1280}},
			{{116*x_1280,2*y_1280},{114*x_1280,10*y_1280},{112*x_1280,18*y_1280},{110*x_1280,27*y_1280},{109*x_1280,34*y_1280},{107*x_1280,43*y_1280},{106*x_1280,51*y_1280},{105*x_1280,59*y_1280},{103*x_1280,67*y_1280}},
			{{132*x_1280,8*y_1280},{130*x_1280,15*y_1280},{127*x_1280,23*y_1280},{124*x_1280,30*y_1280},{121*x_1280,39*y_1280},{118*x_1280,46*y_1280},{115*x_1280,54*y_1280},{113*x_1280,61*y_1280},{110*x_1280,70*y_1280}},
			{{153*x_1280,17*y_1280},{149*x_1280,24*y_1280},{143*x_1280,30*y_1280},{139*x_1280,38*y_1280},{134*x_1280,44*y_1280},{129*x_1280,51*y_1280},{125*x_1280,58*y_1280},{121*x_1280,65*y_1280},{115*x_1280,72*y_1280}},
			{{169*x_1280,30*y_1280},{163*x_1280,35*y_1280},{157*x_1280,41*y_1280},{151*x_1280,47*y_1280},{145*x_1280,53*y_1280},{139*x_1280,58*y_1280},{133*x_1280,64*y_1280},{127*x_1280,70*y_1280},{120*x_1280,78*y_1280}},
			{{180*x_1280,44*y_1280},{174*x_1280,48*y_1280},{167*x_1280,53*y_1280},{159*x_1280,57*y_1280},{153*x_1280,62*y_1280},{146*x_1280,67*y_1280},{140*x_1280,72*y_1280},{133*x_1280,77*y_1280},{126*x_1280,81*y_1280}},
			{{190*x_1280,61*y_1280},{182*x_1280,64*y_1280},{175*x_1280,67*y_1280},{167*x_1280,71*y_1280},{159*x_1280,75*y_1280},{152*x_1280,77*y_1280},{144*x_1280,80*y_1280},{136*x_1280,84*y_1280},{131*x_1280,88*y_1280}}
	};
	private float x_800=0.753f; //0.781
	private float y_480=0.75f;//0.8

	private float[][][] mXy_800x480 = {
			{{ -2*x_800  ,61*y_480},{7*x_800  ,64*y_480},{14*x_800 ,67*y_480},{21*x_800 ,71*y_480},{29*x_800 ,75*y_480},{37*x_800 ,77*y_480},{44*x_800 ,81*y_480},{52*x_800 ,84*y_480},{59*x_800 ,88*y_480}},
			{{8*x_800 ,44*y_480},{15*x_800 ,49*y_480},{21*x_800 ,54*y_480},{29*x_800 ,58*y_480},{36*x_800 ,63*y_480},{42*x_800 ,67*y_480},{49*x_800 ,72*y_480},{56*x_800 ,76*y_480},{63*x_800 ,82*y_480}},
			{{21*x_800 , 30*y_480},{26*x_800 ,35*y_480},{32*x_800 ,41*y_480},{38*x_800 ,47*y_480},{44*x_800 ,53*y_480},{50*x_800 ,59*y_480},{56*x_800 ,64*y_480},{62*x_800 ,71*y_480},{68*x_800 ,76*y_480}},
			{{38*x_800,16*y_480},{43*x_800 ,23*y_480},{47*x_800 ,30*y_480},{51*x_800 ,37*y_480},{56*x_800 ,44*y_480},{61*x_800 ,51*y_480},{65*x_800 ,58*y_480},{69*x_800 ,65*y_480},{74*x_800 ,72*y_480}},
			{{57*x_800 ,7*y_480},{60*x_800 ,15*y_480},{63*x_800 ,23*y_480},{65*x_800 ,30*y_480},{68*x_800 ,38*y_480},{71*x_800 ,46*y_480},{74*x_800 ,54*y_480},{77*x_800 ,62*y_480},{80*x_800 ,69*y_480}},
			{{75*x_800, 2*y_480},{78*x_800,10*y_480},{79*x_800,18*y_480},{80*x_800,26*y_480},{82*x_800,35*y_480},{83*x_800,43*y_480},{85*x_800,51*y_480},{86*x_800,59*y_480},{87*x_800,68*y_480}},
			{{95*x_800, 0*y_480},{95*x_800,9*y_480},{95*x_800,18*y_480},{95*x_800,25*y_480},{95*x_800,34*y_480},{95*x_800,42*y_480},{95*x_800,50*y_480},{95*x_800,59*y_480},{95*x_800,68*y_480}},
			{{116*x_800,2*y_480},{114*x_800,10*y_480},{112*x_800,18*y_480},{110*x_800,27*y_480},{109*x_800,34*y_480},{107*x_800,43*y_480},{106*x_800,51*y_480},{105*x_800,59*y_480},{103*x_800,67*y_480}},
			{{132*x_800,8*y_480},{130*x_800,15*y_480},{127*x_800,23*y_480},{124*x_800,30*y_480},{121*x_800,39*y_480},{118*x_800,46*y_480},{115*x_800,54*y_480},{113*x_800,61*y_480},{110*x_800,70*y_480}},
			{{153*x_800,17*y_480},{149*x_800,24*y_480},{143*x_800,30*y_480},{139*x_800,38*y_480},{134*x_800,44*y_480},{129*x_800,51*y_480},{125*x_800,58*y_480},{121*x_800,65*y_480},{115*x_800,72*y_480}},
			{{169*x_800,30*y_480},{163*x_800,35*y_480},{157*x_800,41*y_480},{151*x_800,47*y_480},{145*x_800,53*y_480},{139*x_800,58*y_480},{133*x_800,64*y_480},{127*x_800,70*y_480},{120*x_800,78*y_480}},
			{{180*x_800,44*y_480},{174*x_800,48*y_480},{167*x_800,53*y_480},{159*x_800,57*y_480},{153*x_800,62*y_480},{146*x_800,67*y_480},{140*x_800,72*y_480},{133*x_800,77*y_480},{126*x_800,81*y_480}},
			{{190*x_800,61*y_480},{182*x_800,64*y_480},{175*x_800,67*y_480},{167*x_800,71*y_480},{159*x_800,75*y_480},{152*x_800,77*y_480},{144*x_800,80*y_480},{136*x_800,84*y_480},{131*x_800,88*y_480}}
	};
	private float[][][] mXY_16 = {
			{{40 ,0}, {33 ,0}, {26 ,0}, {19 ,0}, {12 ,0},  {5 ,0},  {0 ,0}},
			{{40 ,49},{33 ,49},{26 ,49},{19 ,49},{12 ,49}, {5 ,49}, {0 ,49}},
			{{40 ,90},{33 ,93},{26 ,96},{19 ,99},{12 ,102},{5 ,105},{0 ,108}},
			{{44 ,97},{37 ,101},{30 ,105},{24 ,110},{18 ,114},{12  ,119},{5  ,123}},
			{{49 ,103},{43 ,109},{38 ,114},{31 ,120},{26 ,125},{20  ,131},{12  ,136}},
			{{54 ,107},{49 ,113},{45 ,120},{43 ,127},{37 ,133},{33  ,139},{28  ,145}},
			{{60  ,110},{58  ,116},{56 ,124},{54 ,130},{52 ,137},{50 ,144},{48 ,151},{46 ,158},{44 ,165}},
			{{94  ,110},{94  ,116},{94 ,124},{94 ,130},{94 ,137},{94 ,144},{94 ,151},{94 ,158},{94 ,165}},
	};
	private float x_1280_16=1.234f;
	private float y_1280_16=1.24f;
	private float[][][] mXY_16_1280 = {
			{{40*x_1280_16 ,0*y_1280_16}, {33*x_1280_16 ,0*y_1280_16}, {26*x_1280_16 ,0*y_1280_16}, {19*x_1280_16 ,0*y_1280_16}, {12*x_1280_16 ,0*y_1280_16},  {5*x_1280_16 ,0*y_1280_16},  {0*x_1280_16 ,0*y_1280_16}},
			{{40*x_1280_16 ,49*y_1280_16},{33*x_1280_16 ,49*y_1280_16},{26*x_1280_16 ,49*y_1280_16},{19*x_1280_16 ,49*y_1280_16},{12*x_1280_16 ,49*y_1280_16}, {5*x_1280_16 ,49*y_1280_16}, {0*x_1280_16 ,49*y_1280_16}},
			{{40*x_1280_16 ,90*y_1280_16},{33*x_1280_16 ,93*y_1280_16},{26*x_1280_16 ,96*y_1280_16},{19*x_1280_16 ,99*y_1280_16},{12*x_1280_16 ,102*y_1280_16},{5*x_1280_16 ,105*y_1280_16},{0*x_1280_16 ,108*y_1280_16}},
			{{44*x_1280_16 ,97*y_1280_16},{37*x_1280_16 ,101*y_1280_16},{30*x_1280_16 ,105*y_1280_16},{24*x_1280_16 ,110*y_1280_16},{18*x_1280_16 ,114*y_1280_16},{12*x_1280_16  ,119*y_1280_16},{5*x_1280_16  ,123*y_1280_16}},
			{{49*x_1280_16 ,103*y_1280_16},{43*x_1280_16 ,109*y_1280_16},{38*x_1280_16 ,114*y_1280_16},{31*x_1280_16 ,120*y_1280_16},{26*x_1280_16 ,125*y_1280_16},{20*x_1280_16  ,131*y_1280_16},{12*x_1280_16  ,136*y_1280_16}},
			{{54*x_1280_16 ,107*y_1280_16},{49*x_1280_16 ,113*y_1280_16},{45*x_1280_16 ,120*y_1280_16},{43*x_1280_16 ,127*y_1280_16},{37*x_1280_16 ,133*y_1280_16},{33*x_1280_16  ,139*y_1280_16},{28*x_1280_16  ,145*y_1280_16}},
			{{60*x_1280_16  ,110*y_1280_16},{58*x_1280_16  ,116*y_1280_16},{56*x_1280_16 ,124*y_1280_16},{54*x_1280_16 ,130*y_1280_16},{52*x_1280_16 ,137*y_1280_16},{50*x_1280_16,144*y_1280_16},{48*x_1280_16 ,151*y_1280_16},{46*x_1280_16 ,158*y_1280_16},{44*x_1280_16 ,165*y_1280_16}},
			{{94*x_1280_16  ,110*y_1280_16},{94*x_1280_16  ,116*y_1280_16},{94*x_1280_16 ,124*y_1280_16},{94*x_1280_16 ,130*y_1280_16},{94*x_1280_16 ,137*y_1280_16},{94*x_1280_16 ,144*y_1280_16},{94*x_1280_16 ,151*y_1280_16},{94*x_1280_16 ,158*y_1280_16},{94*x_1280_16 ,165*y_1280_16}},
	};
	private float x_800x480_16=0.753f;
	private float y_800x480_16=0.75f;
	private float[][][] mXY_16_800x480 = {
			{{40*x_800x480_16 ,0*y_800x480_16}, {33*x_800x480_16 ,0*y_800x480_16}, {26*x_800x480_16 ,0*y_800x480_16}, {19*x_800x480_16 ,0*y_800x480_16}, {12*x_800x480_16 ,0*y_800x480_16},  {5*x_800x480_16 ,0*y_800x480_16},  {0*x_800x480_16 ,0*y_800x480_16}},
			{{40*x_800x480_16 ,49*y_800x480_16},{33*x_800x480_16 ,49*y_800x480_16},{26*x_800x480_16 ,49*y_800x480_16},{19*x_800x480_16 ,49*y_800x480_16},{12*x_800x480_16 ,49*y_800x480_16}, {5*x_800x480_16 ,49*y_800x480_16}, {0*x_800x480_16 ,49*y_800x480_16}},
			{{40*x_800x480_16 ,90*y_800x480_16},{33*x_800x480_16 ,93*y_800x480_16},{26*x_800x480_16 ,96*y_800x480_16},{19*x_800x480_16 ,99*y_800x480_16},{12*x_800x480_16 ,102*y_800x480_16},{5*x_800x480_16 ,105*y_800x480_16},{0*x_800x480_16 ,108*y_800x480_16}},
			{{44*x_800x480_16 ,97*y_800x480_16},{37*x_800x480_16 ,101*y_800x480_16},{30*x_800x480_16 ,105*y_800x480_16},{24*x_800x480_16 ,110*y_800x480_16},{18*x_800x480_16 ,114*y_800x480_16},{12*x_800x480_16  ,119*y_800x480_16},{5*x_800x480_16  ,123*y_800x480_16}},
			{{49*x_800x480_16 ,103*y_800x480_16},{43*x_800x480_16 ,109*y_800x480_16},{38*x_800x480_16 ,114*y_800x480_16},{31*x_800x480_16 ,120*y_800x480_16},{26*x_800x480_16 ,125*y_800x480_16},{20*x_800x480_16  ,131*y_800x480_16},{12*x_800x480_16  ,136*y_800x480_16}},
			{{54*x_800x480_16 ,107*y_800x480_16},{49*x_800x480_16 ,113*y_800x480_16},{45*x_800x480_16 ,120*y_800x480_16},{43*x_800x480_16 ,127*y_800x480_16},{37*x_800x480_16 ,133*y_800x480_16},{33*x_800x480_16  ,139*y_800x480_16},{28*x_800x480_16  ,145*y_800x480_16}},
			{{60*x_800x480_16  ,110*y_800x480_16},{58*x_800x480_16  ,116*y_800x480_16},{56*x_800x480_16 ,124*y_800x480_16},{54*x_800x480_16 ,130*y_800x480_16},{52*x_800x480_16 ,137*y_800x480_16},{50*x_800x480_16,144*y_800x480_16},{48*x_800x480_16 ,151*y_800x480_16},{46*x_800x480_16 ,158*y_800x480_16},{44*x_800x480_16 ,165*y_800x480_16}},
			{{94*x_800x480_16  ,110*y_800x480_16},{94*x_800x480_16  ,116*y_800x480_16},{94*x_800x480_16 ,124*y_800x480_16},{94*x_800x480_16 ,130*y_800x480_16},{94*x_800x480_16 ,137*y_800x480_16},{94*x_800x480_16 ,144*y_800x480_16},{94*x_800x480_16 ,151*y_800x480_16},{94*x_800x480_16 ,158*y_800x480_16},{94*x_800x480_16 ,165*y_800x480_16}},
	};

	private float x_1600x720_16=1.543f;   //1.5425f;
	private float y_1600x720_16=1.24f;
	private float[][][] mXY_16_1600x720 = {
			{{40*x_1600x720_16 ,0*y_1600x720_16}, {33*x_1600x720_16 ,0*y_1600x720_16}, {26*x_1600x720_16 ,0*y_1600x720_16}, {19*x_1600x720_16 ,0*y_1600x720_16}, {12*x_1600x720_16 ,0*y_1600x720_16},  {5*x_1600x720_16 ,0*y_1600x720_16},  {0*x_1600x720_16 ,0*y_1600x720_16}},
			{{40*x_1600x720_16 ,49*y_1600x720_16},{33*x_1600x720_16 ,49*y_1600x720_16},{26*x_1600x720_16 ,49*y_1600x720_16},{19*x_1600x720_16 ,49*y_1600x720_16},{12*x_1600x720_16 ,49*y_1600x720_16}, {5*x_1600x720_16 ,49*y_1600x720_16}, {0*x_1600x720_16 ,49*y_1600x720_16}},
			{{40*x_1600x720_16 ,90*y_1600x720_16},{33*x_1600x720_16 ,93*y_1600x720_16},{26*x_1600x720_16 ,96*y_1600x720_16},{19*x_1600x720_16 ,99*y_1600x720_16},{12*x_1600x720_16 ,102*y_1600x720_16},{5*x_1600x720_16 ,105*y_1600x720_16},{0*x_1600x720_16 ,108*y_1600x720_16}},
			{{44*x_1600x720_16 ,97*y_1600x720_16},{37*x_1600x720_16 ,101*y_1600x720_16},{30*x_1600x720_16 ,105*y_1600x720_16},{24*x_1600x720_16 ,110*y_1600x720_16},{18*x_1600x720_16 ,114*y_1600x720_16},{12*x_1600x720_16  ,119*y_1600x720_16},{5*x_1600x720_16  ,123*y_1600x720_16}},
			{{49*x_1600x720_16 ,103*y_1600x720_16},{43*x_1600x720_16 ,109*y_1600x720_16},{38*x_1600x720_16 ,114*y_1600x720_16},{31*x_1600x720_16 ,120*y_1600x720_16},{26*x_1600x720_16 ,125*y_1600x720_16},{20*x_1600x720_16  ,131*y_1600x720_16},{12*x_1600x720_16  ,136*y_1600x720_16}},
			{{54*x_1600x720_16 ,107*y_1600x720_16},{49*x_1600x720_16 ,113*y_1600x720_16},{45*x_1600x720_16 ,120*y_1600x720_16},{43*x_1600x720_16 ,127*y_1600x720_16},{37*x_1600x720_16 ,133*y_1600x720_16},{33*x_1600x720_16  ,139*y_1600x720_16},{28*x_1600x720_16  ,145*y_1600x720_16}},
			{{60*x_1600x720_16  ,110*y_1600x720_16},{58*x_1600x720_16  ,116*y_1600x720_16},{56*x_1600x720_16 ,124*y_1600x720_16},{54*x_1600x720_16 ,130*y_1600x720_16},{52*x_1600x720_16 ,137*y_1600x720_16},{50*x_1600x720_16,144*y_1600x720_16},{48*x_1600x720_16 ,151*y_1600x720_16},{46*x_1600x720_16 ,158*y_1600x720_16},{44*x_1600x720_16 ,165*y_1600x720_16}},
			{{94*x_1600x720_16  ,110*y_1600x720_16},{94*x_1600x720_16  ,116*y_1600x720_16},{94*x_1600x720_16 ,124*y_1600x720_16},{94*x_1600x720_16 ,130*y_1600x720_16},{94*x_1600x720_16 ,137*y_1600x720_16},{94*x_1600x720_16 ,144*y_1600x720_16},{94*x_1600x720_16 ,151*y_1600x720_16},{94*x_1600x720_16 ,158*y_1600x720_16},{94*x_1600x720_16 ,165*y_1600x720_16}},
	};

	private float[][][] mXY_1600x720 = {
			{{ -2*x_1600x720_16  ,61*y_1600x720_16},{7*x_1600x720_16  ,64*y_1600x720_16},{14*x_1600x720_16 ,67*y_1600x720_16},{21*x_1600x720_16 ,71*y_1600x720_16},{29*x_1600x720_16 ,75*y_1600x720_16},{37*x_1600x720_16 ,77*y_1600x720_16},{44*x_1600x720_16 ,81*y_1600x720_16},{52*x_1600x720_16 ,84*y_1600x720_16},{59*x_1600x720_16 ,88*y_1600x720_16}},
			{{8*x_1600x720_16 ,44*y_1600x720_16},{15*x_1600x720_16 ,49*y_1600x720_16},{21*x_1600x720_16 ,54*y_1600x720_16},{29*x_1600x720_16 ,58*y_1600x720_16},{36*x_1600x720_16 ,63*y_1600x720_16},{42*x_1600x720_16 ,67*y_1600x720_16},{49*x_1600x720_16 ,72*y_1600x720_16},{56*x_1600x720_16 ,76*y_1600x720_16},{63*x_1600x720_16 ,82*y_1600x720_16}},
			{{21*x_1600x720_16 , 30*y_1600x720_16},{26*x_1600x720_16 ,35*y_1600x720_16},{32*x_1600x720_16 ,41*y_1600x720_16},{38*x_1600x720_16 ,47*y_1600x720_16},{44*x_1600x720_16 ,53*y_1600x720_16},{50*x_1600x720_16 ,59*y_1600x720_16},{56*x_1600x720_16 ,64*y_1600x720_16},{62*x_1600x720_16 ,71*y_1600x720_16},{68*x_1600x720_16 ,76*y_1600x720_16}},
			{{38*x_1600x720_16,16*y_1600x720_16},{43*x_1600x720_16 ,23*y_1600x720_16},{47*x_1600x720_16 ,30*y_1600x720_16},{51*x_1600x720_16 ,37*y_1600x720_16},{56*x_1600x720_16 ,44*y_1600x720_16},{61*x_1600x720_16 ,51*y_1600x720_16},{65*x_1600x720_16 ,58*y_1600x720_16},{69*x_1600x720_16 ,65*y_1600x720_16},{74*x_1600x720_16 ,72*y_1600x720_16}},
			{{57*x_1600x720_16 ,7*y_1600x720_16},{60*x_1600x720_16 ,15*y_1600x720_16},{63*x_1600x720_16 ,23*y_1600x720_16},{65*x_1600x720_16 ,30*y_1600x720_16},{68*x_1600x720_16 ,38*y_1600x720_16},{71*x_1600x720_16 ,46*y_1600x720_16},{74*x_1600x720_16 ,54*y_1600x720_16},{77*x_1600x720_16 ,62*y_1600x720_16},{80*x_1600x720_16 ,69*y_1600x720_16}},
			{{75*x_1600x720_16, 2*y_1600x720_16},{78*x_1600x720_16,10*y_1600x720_16},{79*x_1600x720_16,18*y_1600x720_16},{80*x_1600x720_16,26*y_1600x720_16},{82*x_1600x720_16,35*y_1600x720_16},{83*x_1600x720_16,43*y_1600x720_16},{85*x_1600x720_16,51*y_1600x720_16},{86*x_1600x720_16,59*y_1600x720_16},{87*x_1600x720_16,68*y_1600x720_16}},
			{{95*x_1600x720_16, 0*y_1600x720_16},{95*x_1600x720_16,9*y_1600x720_16},{95*x_1600x720_16,18*y_1600x720_16},{95*x_1600x720_16,25*y_1600x720_16},{95*x_1600x720_16,34*y_1600x720_16},{95*x_1600x720_16,42*y_1600x720_16},{95*x_1600x720_16,50*y_1600x720_16},{95*x_1600x720_16,59*y_1600x720_16},{95*x_1600x720_16,68*y_1600x720_16}},
			{{116*x_1600x720_16,2*y_1600x720_16},{114*x_1600x720_16,10*y_1600x720_16},{112*x_1600x720_16,18*y_1600x720_16},{110*x_1600x720_16,27*y_1600x720_16},{109*x_1600x720_16,34*y_1600x720_16},{107*x_1600x720_16,43*y_1600x720_16},{106*x_1600x720_16,51*y_1600x720_16},{105*x_1600x720_16,59*y_1600x720_16},{103*x_1600x720_16,67*y_1600x720_16}},
			{{132*x_1600x720_16,8*y_1600x720_16},{130*x_1600x720_16,15*y_1600x720_16},{127*x_1600x720_16,23*y_1600x720_16},{124*x_1600x720_16,30*y_1600x720_16},{121*x_1600x720_16,39*y_1600x720_16},{118*x_1600x720_16,46*y_1600x720_16},{115*x_1600x720_16,54*y_1600x720_16},{113*x_1600x720_16,61*y_1600x720_16},{110*x_1600x720_16,70*y_1600x720_16}},
			{{153*x_1600x720_16,17*y_1600x720_16},{149*x_1600x720_16,24*y_1600x720_16},{143*x_1600x720_16,30*y_1600x720_16},{139*x_1600x720_16,38*y_1600x720_16},{134*x_1600x720_16,44*y_1600x720_16},{129*x_1600x720_16,51*y_1600x720_16},{125*x_1600x720_16,58*y_1600x720_16},{121*x_1600x720_16,65*y_1600x720_16},{115*x_1600x720_16,72*y_1600x720_16}},
			{{169*x_1600x720_16,30*y_1600x720_16},{163*x_1600x720_16,35*y_1600x720_16},{157*x_1600x720_16,41*y_1600x720_16},{151*x_1600x720_16,47*y_1600x720_16},{145*x_1600x720_16,53*y_1600x720_16},{139*x_1600x720_16,58*y_1600x720_16},{133*x_1600x720_16,64*y_1600x720_16},{127*x_1600x720_16,70*y_1600x720_16},{120*x_1600x720_16,78*y_1600x720_16}},
			{{180*x_1600x720_16,44*y_1600x720_16},{174*x_1600x720_16,48*y_1600x720_16},{167*x_1600x720_16,53*y_1600x720_16},{159*x_1600x720_16,57*y_1600x720_16},{153*x_1600x720_16,62*y_1600x720_16},{146*x_1600x720_16,67*y_1600x720_16},{140*x_1600x720_16,72*y_1600x720_16},{133*x_1600x720_16,77*y_1600x720_16},{126*x_1600x720_16,81*y_1600x720_16}},
			{{190*x_1600x720_16,61*y_1600x720_16},{182*x_1600x720_16,64*y_1600x720_16},{175*x_1600x720_16,67*y_1600x720_16},{167*x_1600x720_16,71*y_1600x720_16},{159*x_1600x720_16,75*y_1600x720_16},{152*x_1600x720_16,77*y_1600x720_16},{144*x_1600x720_16,80*y_1600x720_16},{136*x_1600x720_16,84*y_1600x720_16},{131*x_1600x720_16,88*y_1600x720_16}}
	};
	private class Point {
		public Point() {
			super();
			//// TODO Auto-generated constructor stub
		}

		public Point(float x, float y) {
			super();
			X = x;
			Y = y;
		}

		float X = 0;
		float Y = 0;
	}

	private Context mContext;

	private Matrix mMatrixBg;
	private Matrix mMatrixF;
	private Matrix mMatrixR;
	private Matrix mMatrixChang;
	private Matrix mMatrixNoChang;

	/**
	16 刻度雷达 只有FR FL RL  RR 矩阵
	 */
	private Matrix mMatrixFR;
	private Matrix mMatrixFL;
	private Matrix mMatrixRL;
	private Matrix mMatrixRR;
	
	private Paint mPaint;
	private Path mFPath = new Path();
	private Path mRPath = new Path();

	private Path mPath = new Path();

	private int mnTYPE = 0; 
	private static boolean mIsRardar_16 = false;//是否是两翼雷达，大众MQB
	public static boolean getIsRardar_16() {
		return mIsRardar_16;
	}

	public static void setIsRardar_16(boolean mMQBType) {
		mIsRardar_16 = mMQBType;
	}
	Bitmap radar_bg_1;
	Bitmap radar_pic;
	Bitmap radarcarbg_16_2;
	
	byte frontLeftMidSide;
	byte frontLeftSide;
	byte frontLeft;
	byte frontRight;
	byte frontRightSide;
	byte frontRightMidSide;
	byte frontMidLeftCenter;
	byte frontMidRightCenter;
	byte rearRightSide;
	byte rearRightMidSide;
	byte rearRight;
	byte rearLeft;
	byte rearLeftSide;
	byte rearLeftMidSide;
	byte rearMidLeftCenter;
	byte rearMidRightCenter;

	private Paint mPaintTest;

	private List<Point> mCoordinateList = null;
	byte[] mRadarDataArray;
	byte[] mRadarRLDataArray;
	byte[] mRadarRRDataArray;
	byte[] mRadarFLDataArray;
	byte[] mRadarFRDataArray;
	
	public RadarView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
		//// TODO Auto-generated constructor stub
		mContext = context;	
		Log.i(TAG, "RadarView init 1");
		initResources();
		initPoint2();
	}

	public void initRadar(){
		initResources();
		initPoint2();
	}

	public RadarView(Context context, AttributeSet attrs) {
		super(context, attrs);
		//// TODO Auto-generated constructor stub
		mContext = context;
		Log.i(TAG, "RadarView init 2");
		initResources();
		initPoint2();
	}


	public RadarView(Context context) {
		super(context);
		//// TODO Auto-generated constructor stub
		mContext = context;
		Log.i(TAG, "RadarView init 3");
		initResources();
		initPoint2();
	}

	private void initPoint2(){
		mMatrixBg = new Matrix();
		if (mIsRardar_16) {
			if (SystemInfo.getInstance().is2400x896()) {
				mMatrixBg.postTranslate(40, 110);
			} else if (SystemInfo.getInstance().is1024x600()) {
				mMatrixBg.postTranslate(10,100);
			} else {
				mMatrixBg.postTranslate(10,60);
			}
		} else {
			//平移 距离
			if(SystemInfo.getInstance().is960x360()){
				mMatrixBg.postTranslate(0, 65);
			} else if (SystemInfo.getInstance().is2000x1200()) {
				mMatrixBg.postTranslate(0, 125);
			} else if (SystemInfo.getInstance().is1280x480()) {
				mMatrixBg.postTranslate(30, 95);
			} else if (SystemInfo.getInstance().is2400x896()) {
				mMatrixBg.postTranslate(30, 155);
			} else if (SystemInfo.getInstance().is1024x600()) {
				mMatrixBg.postTranslate(0, 135);
			} else if (SystemInfo.getInstance().is1200x2000()) {
				mMatrixBg.postTranslate(0, 100);
			} else {
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom) {
					mMatrixBg.postTranslate(20, 125);
				}else {
					mMatrixBg.postTranslate(0, 95);
				}
			}
		}
		if(SystemInfo.getInstance().is1280X720()
				||SystemInfo.getInstance().is1280x800()
				||SystemInfo.getInstance().is1600x720()
				||SystemInfo.getInstance().is1600x600()
				||SystemInfo.getInstance().is1560x720()
				||SystemInfo.getInstance().is1920x720()
				||SystemInfo.getInstance().is2000x1200()
				||SystemInfo.getInstance().is1200x2000()
				||SystemInfo.getInstance().is1920x1200()
				||SystemInfo.getInstance().is1360x800()
				){
			mMatrixFR = new Matrix();
			mMatrixFR.postRotate(180, radar_pic.getWidth() / 2, radar_pic.getHeight() / 2);
			mMatrixFR.postTranslate(130, 60);
		}else if(SystemInfo.getInstance().is800x480()
				||SystemInfo.getInstance().is960x360()){
			mMatrixFR = new Matrix();
			mMatrixFR.postRotate(180, radar_pic.getWidth() / 2, radar_pic.getHeight() / 2);
			mMatrixFR.postTranslate(105*x_800x480_16, 60);
		} else if (SystemInfo.getInstance().is2400x896()) {
			mMatrixFR = new Matrix();
			mMatrixFR.postRotate(180, radar_pic.getWidth() / 2, radar_pic.getHeight() / 2);
			mMatrixFR.postTranslate(135,110 );
		}else if (SystemInfo.getInstance().is1024x600()) {
			mMatrixFR = new Matrix();
			mMatrixFR.postRotate(180, radar_pic.getWidth() / 2, radar_pic.getHeight() / 2);
			mMatrixFR.postTranslate(105,100 );
		}else {
			mMatrixFR = new Matrix();
			mMatrixFR.postRotate(180, radar_pic.getWidth() / 2, radar_pic.getHeight() / 2);
			mMatrixFR.postTranslate(105, 60);
		}

		if (SystemInfo.getInstance().is2400x896()) {
			mMatrixFL = new Matrix();
			mMatrixFL.postScale(1, -1);//镜像垂直翻转
			mMatrixFL.postTranslate(40,radar_pic.getHeight() + 110);
		}else if (SystemInfo.getInstance().is1024x600()) {
			mMatrixFL = new Matrix();
			mMatrixFL.postScale(1, -1);//镜像垂直翻转
			mMatrixFL.postTranslate(10,radar_pic.getHeight() + 100);
		}else {
			mMatrixFL = new Matrix();
			mMatrixFL.postScale(1, -1);//镜像垂直翻转
			mMatrixFL.postTranslate(10,radar_pic.getHeight() + 60);
		}


		if(SystemInfo.getInstance().is1280X720()
				||SystemInfo.getInstance().is1280x800()
				||SystemInfo.getInstance().is1600x720()
				||SystemInfo.getInstance().is1600x600()
				||SystemInfo.getInstance().is1560x720()
				||SystemInfo.getInstance().is1920x720()
				||SystemInfo.getInstance().is2000x1200()
				||SystemInfo.getInstance().is1200x2000()
				||SystemInfo.getInstance().is1920x1200()
				||SystemInfo.getInstance().is1360x800()){
			mMatrixRL = new Matrix();
			mMatrixRL.postTranslate(10, 265);
		}else if(SystemInfo.getInstance().is800x480()
				||SystemInfo.getInstance().is960x360()){
			mMatrixRL = new Matrix();
			mMatrixRL.postTranslate(10, 185);
		} else if (SystemInfo.getInstance().is2400x896()) {
			mMatrixRL = new Matrix();
			mMatrixRL.postTranslate(40, 275);
		}else if (SystemInfo.getInstance().is1024x600()) {
			mMatrixRL = new Matrix();
			mMatrixRL.postTranslate(10, 265);
		}else {
			mMatrixRL = new Matrix();
			mMatrixRL.postTranslate(10, 225);
		}


		if(SystemInfo.getInstance().is1280X720()
				||SystemInfo.getInstance().is1280x800()
				||SystemInfo.getInstance().is1600x600()
				||SystemInfo.getInstance().is1600x720()
				||SystemInfo.getInstance().is1560x720()
				||SystemInfo.getInstance().is1920x720()
				||SystemInfo.getInstance().is2000x1200()
				||SystemInfo.getInstance().is1200x2000()
				||SystemInfo.getInstance().is1920x1200()
				||SystemInfo.getInstance().is1360x800()){
			mMatrixRR = new Matrix();
			mMatrixRR.postScale(-1, 1);//镜像水平翻转
			mMatrixRR.postTranslate(radar_pic.getWidth() + 130, 265); //左右平移到相关位置
		}else if(SystemInfo.getInstance().is800x480()
				||SystemInfo.getInstance().is960x360()){
			mMatrixRR = new Matrix();
			mMatrixRR.postScale(-1, 1);//镜像水平翻转
			mMatrixRR.postTranslate(radar_pic.getWidth() + 105*x_800x480_16+5, 185);
		} else if (SystemInfo.getInstance().is2400x896()) {
			mMatrixRR = new Matrix();
			mMatrixRR.postScale(-1, 1);//镜像水平翻转
			mMatrixRR.postTranslate(radar_pic.getWidth() + 135, 275);
		}else if (SystemInfo.getInstance().is1024x600()) {
			mMatrixRR = new Matrix();
			mMatrixRR.postScale(-1, 1);//镜像水平翻转
			mMatrixRR.postTranslate(radar_pic.getWidth() + 105, 265);
		}else {
			mMatrixRR = new Matrix();
			mMatrixRR.postScale(-1, 1);//镜像水平翻转
			mMatrixRR.postTranslate(radar_pic.getWidth() + 105, 225);
		}

		mMatrixF = new Matrix();
		if (SystemInfo.getInstance().is1280x480()){
			mMatrixF.postTranslate(30, 0);
		} else if (SystemInfo.getInstance().is2400x896()) {
			mMatrixF.postTranslate(30, 55);
		} else if (SystemInfo.getInstance().is1024x600()) {
			mMatrixF.postTranslate(0, 40);
		} else {
			mMatrixF.postTranslate(0, 0);
		}

		mMatrixR = new Matrix();
		mMatrixR.postRotate(180, radar_pic.getWidth()/2, radar_pic.getHeight()/2);
		if(SystemInfo.getInstance().is1280X720()
				|| SystemInfo.getInstance().is1280x800()
				|| SystemInfo.getInstance().is1600x600()
				|| SystemInfo.getInstance().is1600x720()
				|| SystemInfo.getInstance().is1560x720()
				|| SystemInfo.getInstance().is1920x720()
				|| SystemInfo.getInstance().is1920x1200()
				|| SystemInfo.getInstance().is1360x800()
				|| SystemInfo.getInstance().is1024x600()){
			mMatrixR.postTranslate(0, 405);
		}else if(SystemInfo.getInstance().is800x480()){
			mMatrixR.postTranslate(0, 326);
		}else if(SystemInfo.getInstance().is960x360()){
			mMatrixR.postTranslate(0, 260);
		} else if (SystemInfo.getInstance().is1280x480()) {
			mMatrixR.postTranslate(25, 355);
		} else if (SystemInfo.getInstance().is2400x896()) {
			mMatrixR.postTranslate(30, 425);
		} else if (SystemInfo.getInstance().is2000x1200()) {
			mMatrixR.postTranslate(0, 465);
		}else if (SystemInfo.getInstance().is1200x2000()){
			mMatrixR.postTranslate(0, 415);
		} else{
			mMatrixR.postTranslate(0, 365);
		}

		mMatrixChang  = new Matrix();
		mMatrixChang.postRotate(90, radar_pic.getWidth()/2, radar_pic.getHeight()/2);

		mMatrixNoChang  = new Matrix();
		mMatrixNoChang.postTranslate(0, 0);

	}

	private void initResources() {
		mPaint = new Paint();
		mPaint.setColor(-12105913);
////		 mPaint.setColor(Color.rgb(0x42, 0x42, 0x42));
		mPaint.setAntiAlias(true);
		mPaint.setFilterBitmap(true);

		mPaintTest = new Paint();
		mPaintTest.setColor(Color.BLUE);
		mPaintTest.setAntiAlias(true);

		mPaintTest.setStyle(Paint.Style.STROKE);
		mPaintTest.setStrokeJoin(Paint.Join.ROUND);
		mPaintTest.setStrokeCap(Paint.Cap.ROUND);
		mPaintTest.setStrokeWidth(3);
		Log.i(TAG, "initResources mIsRardar_16 = " + mIsRardar_16);
		mCoordinateList = new ArrayList<RadarView.Point>();
		if (!mIsRardar_16) {
			mRadarDataArray = new byte[12];
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom) {
				radar_bg_1 = BitmapFactory.decodeResource(mContext.getResources(),
						R.drawable.radarcarbg_my2);
			}else {
				radar_bg_1 = BitmapFactory.decodeResource(mContext.getResources(),
						R.drawable.radarcarbg);
			}
			radar_pic = BitmapFactory.decodeResource(mContext.getResources(),
					R.drawable.radarfront);
		} else {
			if (mRadarRLDataArray == null || mRadarRRDataArray == null
					|| mRadarFLDataArray == null || mRadarFRDataArray == null) {
				mRadarRLDataArray = new byte[4];
				mRadarRRDataArray = new byte[4];
				mRadarFLDataArray = new byte[4];
				mRadarFRDataArray = new byte[4];
				radar_bg_1 = BitmapFactory.decodeResource(mContext.getResources(),
						R.drawable.radarcarbg_16);
				radar_pic = BitmapFactory.decodeResource(mContext.getResources(),
						R.drawable.radarfront_16);
				if(CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360){
					radarcarbg_16_2 = BitmapFactory.decodeResource(mContext.getResources(),
							R.drawable.radarcarbg_16_2_tiguan);
				}else {
					radarcarbg_16_2 = BitmapFactory.decodeResource(mContext.getResources(),
							R.drawable.radarcarbg_16_2);
				}
			}
		}


	}
	private static final int StaticfrontLeftSideRadar = 0;//
	private static final int StaticfrontLeftRadar = 1;//
	private static final int StaticfrontMidLeftCenterRadar = 2;//
	private static final int StaticfrontMidRightCenterRadar = 3;//
	private static final int StaticfrontRightRadar = 4;//
	private static final int StaticfrontRightSideRadar = 5;//
	private static final int StaticrearLeftSideRadar = 6;//
	private static final int StaticrearLeftRadar = 7;//
	private static final int StaticrearMidLeftCenterRadar = 8;//
	private static final int StaticrearMidRightCenterRadar = 9;//
	private static final int StaticrearRightRadar = 10;//
	private static final int StaticrearRightSideRadar = 11;//

	private void initRadarArrary(byte[] data,byte midside,byte side,byte leftorriht,byte mid){
		if(data==null){
			return;
		}
		data[0] = midside;
		data[1] = side;
		data[2] = leftorriht;
		data[3] = mid;
	}

	private void decodeRadarData_16() {
		Log.i(TAG, "decodeRadarData_16");
		initRadarArrary(mRadarRLDataArray, rearLeftMidSide, rearLeftSide, rearLeft, rearMidLeftCenter);
		initRadarArrary(mRadarRRDataArray,rearRightMidSide,rearRightSide,rearRight,rearMidRightCenter);
		initRadarArrary(mRadarFLDataArray,frontLeftMidSide,frontLeftSide,frontLeft,frontMidLeftCenter);
		initRadarArrary(mRadarFRDataArray,frontRightMidSide,frontRightSide,frontRight,frontMidRightCenter);
	}

	private void decodeRadarData() {
		if (mCoordinateList.size() > 0) {
			mCoordinateList.clear();
		}
		frontLeftSide = (byte) (mRadarDataArray[StaticfrontLeftSideRadar]%9);
		frontLeft = (byte) (mRadarDataArray[StaticfrontLeftRadar]%9);
		frontMidLeftCenter = (byte) (mRadarDataArray[StaticfrontMidLeftCenterRadar]%9);
		frontMidRightCenter =(byte) (mRadarDataArray[StaticfrontMidRightCenterRadar]%9);
		frontRight = (byte) (mRadarDataArray[StaticfrontRightRadar]%9);
		frontRightSide = (byte) (mRadarDataArray[StaticfrontRightSideRadar]%9);

		rearLeftSide = (byte) (mRadarDataArray[StaticrearLeftSideRadar]%9);
		rearLeft = (byte) (mRadarDataArray[StaticrearLeftRadar]%9);
		rearMidLeftCenter = (byte) (mRadarDataArray[StaticrearMidLeftCenterRadar]%9);
		rearMidRightCenter = (byte) (mRadarDataArray[StaticrearMidRightCenterRadar]%9);
		rearRight= (byte) (mRadarDataArray[StaticrearRightRadar]%9);
		rearRightSide= (byte) (mRadarDataArray[StaticrearRightSideRadar]%9);
	}

	public void setRadarData_16(byte[] data){
		if (data==null){
			return;
		}
		frontLeftMidSide = (byte) (data[0] % 7);
		frontLeftSide = (byte) (data[1] % 7);
		frontLeft = (byte) (data[2] % 7);
		frontRight = (byte) (data[3] % 7);
		frontRightSide = (byte) (data[4] % 7);
		frontRightMidSide = (byte) (data[5] % 7);
		frontMidLeftCenter = (byte) (data[6] % 9);
		frontMidRightCenter = (byte) (data[7] % 9);
		rearRightSide = (byte) (data[8] % 7);
		rearRightMidSide = (byte) (data[9] % 7);
		rearRight = (byte) (data[10] % 7);
		rearLeft = (byte) (data[11] % 7);
		rearLeftSide = (byte) (data[12] % 7);
		rearLeftMidSide = (byte) (data[13] % 7);
		rearMidLeftCenter = (byte) (data[14] % 9);
		rearMidRightCenter = (byte) (data[15] % 9);
		Log.i(TAG, "frontLeftMidSide = " + frontLeftMidSide);
		Log.i(TAG, "frontLeftSide = " + frontLeftSide);
		Log.i(TAG, "frontLeft = " + frontLeft);
		Log.i(TAG, "frontRight = " + frontRight);
		Log.i(TAG, "frontRightSide = " + frontRightSide);
		Log.i(TAG, "frontRightMidSide = " + frontRightMidSide);
		Log.i(TAG, "frontMidLeftCenter = " + frontMidLeftCenter);
		Log.i(TAG, "frontMidRightCenter = " + frontMidRightCenter);

		decodeRadarData_16();
		invalidate();
	}

	public void setRadarData(byte[] data){
		if (data==null||mRadarDataArray==null){
			return;
		}
		for (int i = 0; i < data.length; i++) {
			mRadarDataArray[i]=data[i];
		}

		decodeRadarData();
		invalidate();
	}

	private void setPath_16(byte[] data,Canvas paramCanvas) {
		mPath.reset();
		int k = 0;
		for (int i = 0;i < 4 ; i++){
			if (i == 2) {
				if (data[i] == 0) {
					k = k + 4;
					continue;
				}
				else {
					mPath.moveTo(mXY_16[k][data[i]][0], mXY_16[k][data[i]][1]);
					mPath.quadTo(mXY_16[k+1][data[i]][0], mXY_16[k+1][data[i]][1],
							mXY_16[k+2][data[i]][0], mXY_16[k+2][data[i]][1]);
					mPath.quadTo(mXY_16[k+3][data[i]][0], mXY_16[k+3][data[i]][1],
							mXY_16[k+4][data[i]][0], mXY_16[k+4][data[i]][1]);
					mPath.lineTo(mXY_16[k+4][data[i]-1][0], mXY_16[k+4][data[i]-1][1]);
					mPath.quadTo(mXY_16[k+3][data[i]-1][0], mXY_16[k+3][data[i]-1][1],
							mXY_16[k+2][data[i]-1][0], mXY_16[k+2][data[i]-1][1]);
					mPath.quadTo(mXY_16[k+1][data[i]-1][0], mXY_16[k+1][data[i]-1][1],
							mXY_16[k][data[i]-1][0], mXY_16[k][data[i]-1][1]);
					mPath.lineTo(mXY_16[k][data[i]][0], mXY_16[k][data[i]][1]);
					k = k + 4;
				}
			}
			else {
				if (data[i] == 0) {
					k++;
					continue;
				}
				mPath.moveTo(mXY_16[k][data[i]][0], mXY_16[k][data[i]][1]);
				mPath.lineTo(mXY_16[k+1][data[i]][0], mXY_16[k+1][data[i]][1]);
				mPath.lineTo(mXY_16[k+1][data[i]-1][0], mXY_16[k+1][data[i]-1][1]);
				mPath.lineTo(mXY_16[k][data[i]-1][0], mXY_16[k][data[i]-1][1]);
				mPath.lineTo(mXY_16[k][data[i]][0], mXY_16[k][data[i]][1]);
				k++;
			}
			
		}
		mPath.close();
		paramCanvas.save();
		final Paint paint = new Paint();
		paint.setAntiAlias(true);
		paint.setFilterBitmap(true);
		paint.setDither(true);
		
		paramCanvas.clipPath(mPath);
		paramCanvas.drawARGB(0, 0, 0, 0);
		paramCanvas.drawPath(mPath, paint);
		final Rect rect = new Rect(0, 0, radar_pic.getWidth(), radar_pic.getHeight());
		paint.setXfermode(new PorterDuffXfermode(Mode.SRC_IN));
		paramCanvas.drawBitmap(radar_pic, rect, rect, paint);
		paramCanvas.restore();
	}
	
	private void setFPath() {

		if(mRadarDataArray == null ){
			return;
		}
		//前雷达无数据不画线
		if(isNoFrontData()){
			mFPath.reset();
			return;
		}
		mFPath.reset();
		mFPath.moveTo(mXY[0][frontLeftSide][0], mXY[0][frontLeftSide][1]);

		int i = 1;
		for (i = 1; i < 13; i=i+2) {
			mFPath.quadTo(mXY[i][mRadarDataArray[(i-1)/2]][0],mXY[i][mRadarDataArray[(i-1)/2]][1],
				mXY[i+1][mRadarDataArray[(i-1)/2]][0],mXY[i+1][mRadarDataArray[(i-1)/2]][1]);
			if (i >= 11) {
				mFPath.lineTo(mXY[i+1][8][0],mXY[i+1][8][1]);
			} else {
				mFPath.lineTo(mXY[i+1][mRadarDataArray[(i-1)/2+1]][0],mXY[i+1][mRadarDataArray[(i-1)/2+1]][1]);
			}
		}
		mFPath.lineTo(mXY[0][8][0],mXY[0][8][1]);
		mFPath.lineTo(mXY[0][frontLeftSide][0], mXY[0][frontLeftSide][1]);
		mFPath.close();
	}
	private void setRPath() {
		if(mRadarDataArray==null){
			return;
		}
		//后雷达无数据不画线
		if(isNoRearData()){
			mRPath.reset();
			return;
		}
		mRPath.reset();
		mRPath.moveTo(mXY[0][rearRightSide][0], mXY[0][rearRightSide][1]);
		int i = 1;
		for (i = 1; i < 13; i=i+2) {
			mRPath.quadTo(mXY[i][mRadarDataArray[11-(i-1)/2]][0],mXY[i][mRadarDataArray[11-(i-1)/2]][1],
				mXY[i+1][mRadarDataArray[11-(i-1)/2]][0],mXY[i+1][mRadarDataArray[11-(i-1)/2]][1]);
			if (i >= 11) {
				mRPath.lineTo(mXY[i+1][8][0],mXY[i+1][8][1]);
			}
			else {
				mRPath.lineTo(mXY[i+1][mRadarDataArray[10-(i-1)/2]][0],mXY[i+1][mRadarDataArray[10-(i-1)/2]][1]);
			}
		}

		mRPath.lineTo(mXY[0][8][0],mXY[0][8][1]);
		mRPath.lineTo(mXY[0][rearRightSide][0], mXY[0][rearRightSide][1]);
		mRPath.close();
	}

	private boolean isNoFrontData(){
		if(frontLeftSide == 8
		&& frontLeft == 8
		&& frontMidLeftCenter == 8
		&& frontMidRightCenter == 8
		&& frontRight == 8
		&& frontRightSide == 8){
			return true;
		}
		return false;
	}

	private boolean isNoRearData(){
		if(rearLeftSide == 8
				&& rearLeft == 8
				&& rearMidLeftCenter == 8
				&& rearMidRightCenter == 8
				&& rearRight == 8
				&& rearRightSide == 8){
			return true;
		}
		return false;
	}

	private void doFDraw(Canvas paramCanvas) {
			paramCanvas.save();
			setFPath();
			final Paint paint = new Paint();
			paint.setAntiAlias(true);
			paint.setFilterBitmap(true);
			paint.setDither(true);
			
			paramCanvas.clipPath(mFPath);
			paramCanvas.drawARGB(0, 0, 0, 0);
			paramCanvas.drawPath(mFPath, paint);
			final Rect rect = new Rect(0, 0, radar_pic.getWidth(), radar_pic.getHeight());
			paint.setXfermode(new PorterDuffXfermode(Mode.SRC_IN));
			paramCanvas.drawBitmap(radar_pic, rect, rect, paint);
			paramCanvas.restore();
	}
	
	private void doRDraw(Canvas paramCanvas) {
		setRPath();
		paramCanvas.save();
		final Paint paint = new Paint();
		paint.setAntiAlias(true);
		paint.setFilterBitmap(true);
		paint.setDither(true);
		
		paramCanvas.clipPath(mRPath);
		paramCanvas.drawARGB(0, 0, 0, 0);
		paramCanvas.drawPath(mRPath, paint);
		final Rect rect = new Rect(0, 0, radar_pic.getWidth(), radar_pic.getHeight());
		paint.setXfermode(new PorterDuffXfermode(Mode.SRC_IN));
		paramCanvas.drawBitmap(radar_pic, rect, rect, paint);
		paramCanvas.restore();
	}

	/**
	 * 重点在于 onDraw的重写
	 * @param paramCanvas
	 */
	@Override
	protected void onDraw(Canvas paramCanvas) {
////		paramCanvas.scale((float)0.5, (float)0.5);
////		paramCanvas.rotate(90, getWidth()/2-100, getHeight()/2);
		
////		 Log.i("RadarView", "onDraw");
		Log.i(TAG, "onDraw");
		super.onDraw(paramCanvas);
		Bitmap output = null;
		if (!mIsRardar_16) {
			// 2000x1200 mcc400 mnc137 后雷达显示不全 调整高度
			if (SystemInfo.getInstance().is2000x1200()){
				output = Bitmap.createBitmap(220, 630, Config.ARGB_8888);
			}else {
				output = Bitmap.createBitmap(220, 530, Config.ARGB_8888);
			}
		} else {
			//output = Bitmap.createBitmap(1000,1000, Config.ARGB_8888);
			//16 刻度雷达 单独处理
			if(SystemInfo.getInstance().is1280X720()
					||SystemInfo.getInstance().is1280x800()
					||SystemInfo.getInstance().is1600x600()
					||SystemInfo.getInstance().is1600x720()
					||SystemInfo.getInstance().is1560x720()
					||SystemInfo.getInstance().is1920x720()
					||SystemInfo.getInstance().is2000x1200()
					||SystemInfo.getInstance().is1200x2000()
					||SystemInfo.getInstance().is1920x1200()
					||SystemInfo.getInstance().is1360x800()){
				mXY_16= mXY_16_1280;
			}
			if(SystemInfo.getInstance().is800x480()
					||SystemInfo.getInstance().is960x360()){
				mXY_16=mXY_16_800x480;
			}
			onDraw_16(paramCanvas);
			return;
		}

		if(SystemInfo.getInstance().is1280X720()
				||SystemInfo.getInstance().is1280x800()
				||SystemInfo.getInstance().is1600x600()
				||SystemInfo.getInstance().is1600x720()
				||SystemInfo.getInstance().is1560x720()
				||SystemInfo.getInstance().is1920x720()
				||SystemInfo.getInstance().is2000x1200()
				||SystemInfo.getInstance().is1200x2000()
				||SystemInfo.getInstance().is1920x1200()
				||SystemInfo.getInstance().is1360x800()){
			mXY= mXY_1280;
		}
		if(SystemInfo.getInstance().is800x480()
		||SystemInfo.getInstance().is960x360()){
			Log.i(TAG,"is 800 x 400 radar");
			mXY= mXy_800x480;
		}
		//前雷达
		Canvas canvas = new Canvas(output);
		int outputWidth = 200;
		int outputHeight = 130;
		if( SystemInfo.getInstance().is1600x600()
		|| SystemInfo.getInstance().is1600x720()
		|| SystemInfo.getInstance().is1560x720()
		|| SystemInfo.getInstance().is1920x720()
		|| SystemInfo.getInstance().is2000x1200()
		||SystemInfo.getInstance().is1200x2000()
		|| SystemInfo.getInstance().is1280X720()
		|| SystemInfo.getInstance().is1920x1200()
		|| SystemInfo.getInstance().is1280x800()
		||SystemInfo.getInstance().is1360x800()
		) {
			outputWidth = 220;
		}

		if(getResources().getDisplayMetrics().densityDpi == 240){
			outputHeight = 93;
		}

		Bitmap outputF = Bitmap.createBitmap(outputWidth, outputHeight , Config.ARGB_8888);
		Canvas canvasF = new Canvas(outputF);
		doFDraw(canvasF);
		canvas.drawBitmap(outputF, mMatrixF, null);
		canvas.drawBitmap(radar_bg_1, mMatrixBg, null);
		//后雷达
		Bitmap outputR = Bitmap.createBitmap(outputWidth, outputHeight , Config.ARGB_8888);
		Canvas canvasR = new Canvas(outputR);
		doRDraw(canvasR);
		canvas.drawBitmap(outputR,mMatrixR,null);////

		if (mnTYPE == 0) {
			Matrix MatrixChang  = new Matrix();
			int w = output.getWidth()/2;
			int h = output.getHeight()/2;

			MatrixChang.postRotate(-90,110,265);
			MatrixChang.postTranslate(400,0);

			paramCanvas.drawBitmap(output, MatrixChang, null);
////			Matrix MatrixChang2  = new Matrix();
////			MatrixChang2.postTranslate(0,-400);
////			paramCanvas.drawBitmap(output, MatrixChang2, null);
		}else if(mnTYPE == 1){
			Matrix MatrixNoChang  = new Matrix();
			//MatrixNoChang.postTranslate(824, 35);
			paramCanvas.drawBitmap(output, MatrixNoChang, null);
		}else {
			Matrix MatrixChang  = new Matrix();
			if(SystemInfo.getInstance().is960x360()){
				MatrixChang.postRotate(-90, 110, 180);
				MatrixChang.postTranslate(200, -90);
			}else {
				MatrixChang.postRotate(-90, 110, 265);
				MatrixChang.postTranslate(275, -90);
			}

			paramCanvas.drawBitmap(output, MatrixChang, null);
		}

	}

	private void onDraw_16(Canvas paramCanvas){
		Log.i(TAG, "onDraw_16");
		Bitmap output = null;
		output = Bitmap.createBitmap(300, 530, Config.ARGB_8888);

		Canvas canvas = new Canvas(output);
		canvas.drawBitmap(radar_bg_1, mMatrixBg, null);
		canvas.drawBitmap(radarcarbg_16_2, mMatrixBg, null);
		int with_scale=94;
		int heigth_scale=165;

		if(SystemInfo.getInstance().is1280X720()
				||SystemInfo.getInstance().is1280x800()
				||SystemInfo.getInstance().is1600x600()
				||SystemInfo.getInstance().is1600x720()
				||SystemInfo.getInstance().is1560x720()
				||SystemInfo.getInstance().is1920x720()
				||SystemInfo.getInstance().is2000x1200()
				||SystemInfo.getInstance().is1200x2000()
				||SystemInfo.getInstance().is1920x1200()
				||SystemInfo.getInstance().is1360x800()){
			with_scale=116; //
			heigth_scale=205; //
		}
		if(SystemInfo.getInstance().is800x480()
		||SystemInfo.getInstance().is960x360()){
			with_scale=(int)(94*x_800x480_16);
			heigth_scale=(int)(165*(y_800x480_16));
		}
		Bitmap outputOrther = Bitmap.createBitmap(with_scale,heigth_scale, Config.ARGB_8888);
		Canvas canvasOrther = new Canvas(outputOrther);
		for (int i = 0; i < mRadarFLDataArray.length; i++) {
			Log.i(TAG, "onDraw_16 mRadarFLDataArray[" + i + "] = " + mRadarFLDataArray[i]);
		}
		setPath_16(mRadarRRDataArray, canvasOrther);
		canvas.drawBitmap(outputOrther, mMatrixRR, null);
		outputOrther = Bitmap.createBitmap(with_scale,heigth_scale, Config.ARGB_8888);
		canvasOrther = new Canvas(outputOrther);
		setPath_16(mRadarFLDataArray, canvasOrther);
		canvas.drawBitmap(outputOrther, mMatrixFL, null);
		outputOrther = Bitmap.createBitmap(with_scale,heigth_scale, Config.ARGB_8888);
		canvasOrther = new Canvas(outputOrther);
		setPath_16(mRadarFRDataArray, canvasOrther);
		canvas.drawBitmap(outputOrther, mMatrixFR, null);
		outputOrther = Bitmap.createBitmap(with_scale,heigth_scale, Config.ARGB_8888);
		canvasOrther = new Canvas(outputOrther);
		setPath_16(mRadarRLDataArray, canvasOrther);
		canvas.drawBitmap(outputOrther, mMatrixRL, null);

		if (mnTYPE == 0) {
			Matrix MatrixChang  = new Matrix();
			int w = output.getWidth()/2;
			int h = output.getHeight()/2;
			MatrixChang.postRotate(-90, 110, 265);
			MatrixChang.postTranslate(400, 0);
			paramCanvas.drawBitmap(output, MatrixChang, null);
		} else if(mnTYPE == 1){
			Matrix MatrixNoChang  = new Matrix();
			paramCanvas.drawBitmap(output, MatrixNoChang, null);
		} else {
			Matrix MatrixChang  = new Matrix();
			MatrixChang.postRotate(-90,110,265);
			MatrixChang.postScale(1.2f,1.2f);
			if(SystemInfo.getInstance().is800x480()
			||SystemInfo.getInstance().is960x360()){
				MatrixChang.postTranslate(235, -220);
			}else {
				MatrixChang.postTranslate(255, -120);
			}
			paramCanvas.drawBitmap(output, MatrixChang, null);
		}
	}

	@Override
	protected void onMeasure(int paramInt1, int paramInt2) {
		super.onMeasure(paramInt1, paramInt2);
		////setMeasuredDimension(220, 600);
	}

	@Override
	protected void onLayout(boolean paramBoolean, int paramInt1, int paramInt2,
	                        int paramInt3, int paramInt4) {
		super.onLayout(paramBoolean, paramInt1, paramInt2, paramInt3, paramInt4);
	}
	//int mChangLayout = 1;//默认是：竖直雷达  。横向雷达 则 type 2
	public void setTYPE(int TYPE){
		mnTYPE = TYPE;
	}


}
