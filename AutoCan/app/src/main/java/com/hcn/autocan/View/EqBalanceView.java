package com.hcn.autocan.View;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Point;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import com.hcn.autocan.R;

public class EqBalanceView extends ImageView implements View.OnTouchListener,
		Runnable {

	private float mCurrentX = 0.0F;
	private float mCurrentY = 0.0F;
	private Point mCurrLevel = new Point(-1, -1);
	private Point mTempLevel = new Point(-1, -1);

	private Bitmap mThumbBitmap = null;

	private int mThumbResID= R.drawable.balance_thumb;

	private boolean mIsMoveBalance = false;
	private boolean mHavePresetValue = false; 

	private PaintFlagsDrawFilter mDrawFilter = null;
	private EqBalanceDrag mEqBalanceDrag = null;

	private long mLastTime = 0;
	private boolean mAnimationFlag = false;
	private Thread mAnimationThread = null;

	private Context mContext = null;
	private RedrawHandle mRedrawHandle = null;
	private EqBalanceListener mEqBalanceListener = null;

	private int mInitBalanceX = 0;
	private int mInitBalanceY = 0;

	private int mThumbWidth = 0;
	private int mThumbHeight = 0;
	private float mThumbUnitGapX = 0.0F;
	private float mThumbUnitGapY = 0.0F;

	private int mBalanceMax = 0;
	private int mBalanceMin = 0;

	private int mBalanceDepth=15;
	public void setmBalanceDepth(int mBalanceDepth) {
		this.mBalanceDepth = mBalanceDepth;
	}

	public void setmThumbResID(int mThumbResID) {
		this.mThumbResID = mThumbResID;
	}

	public interface EqBalanceListener {
		public abstract void onMotionBegin();
		public abstract void onMotionChanged(int x, int y, boolean bUpdate);
		public abstract void onMotionFinished();
		public abstract void onSetBalanceValue(Object object, boolean bUpdate);
	}

	public EqBalanceView(Context context) {
		super(context);
	}

	public EqBalanceView(Context context, AttributeSet attrs) {
		this(context, attrs, 0);
	}

	public EqBalanceView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);

		mContext = context;
		mRedrawHandle = new RedrawHandle();
		mDrawFilter = new PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG
				| Paint.FILTER_BITMAP_FLAG);

		mThumbBitmap= BitmapFactory.decodeResource(context.getResources(),mThumbResID);

		if (null != mThumbBitmap) {
			mThumbWidth = mThumbBitmap.getWidth();
			mThumbHeight = mThumbBitmap.getHeight();
		}

		mBalanceMax = (mBalanceDepth - 1) / 2;
		mBalanceMin = -1 * mBalanceMax;

		setOnTouchListener(this);
	}

	@Override
	public void run() {
		long currTime = 0;
		long diffTime = 0;

		while ((!Thread.currentThread().isInterrupted() && mAnimationFlag)
				&& (this.mAnimationFlag)) {

			if (null != mEqBalanceDrag) {

				if (mIsMoveBalance) {
					currTime = System.currentTimeMillis();
					diffTime = currTime - mLastTime;

					if (diffTime >= 50L) {
						mLastTime = currTime;
						mRedrawHandle
								.sendEmptyMessage(RedrawHandle.WM_UPDATE_BALANCE);
					} else {
						try {
							Thread.sleep(25L);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}
				} else {
					try {
						Thread.sleep(50L);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			} else {
				try {
					Thread.sleep(50L);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public void monitorThreadStart() {
		mAnimationFlag = true;

		if ((mAnimationThread == null) || (!mAnimationThread.isAlive())) {
			mAnimationThread = new Thread(this);
			mAnimationThread.start();
		}
	}

	public void monitorThreadStop() {
		super.onDetachedFromWindow();
		mAnimationFlag = false;
	}

	public void setEqBalanceListener(EqBalanceListener eqBalanceListener) {
		if (null != eqBalanceListener) {
			mEqBalanceListener = eqBalanceListener;
		}
	}


	public Point getBalanceThumbXY(Point level) {
		Point thumbPoint = new Point(0, 0);

		thumbPoint.x = mThumbWidth / 2
				+ (int) (level.x * mThumbUnitGapX * 1.0F);
		thumbPoint.y = mThumbHeight / 2
				+ (int) (level.y * mThumbUnitGapY * 1.0F);

		return thumbPoint;
	}


	public Point getBalanceLevel(float fx, float fy) {
		Point pointLevel = new Point(0, 0);

		int x = Math.round(fx);
		int y = Math.round(fy);

		int nDragRangeW = (getWidth() - mThumbWidth) + (int) mThumbUnitGapX;
		int nDragRangeH = (getHeight() - mThumbHeight) + (int) mThumbUnitGapY;

		int nMarginW = (getWidth() - nDragRangeW) / 2;
		int nMarginH = (getHeight() - nDragRangeH) / 2;

		x = (x < nMarginW) ? nMarginW : x;
		x = (x > nMarginW + nDragRangeW) ? nMarginW + nDragRangeW : x;

		y = (y < nMarginH) ? nMarginH : y;
		y = (y > nMarginH + nDragRangeH) ? nMarginH + nDragRangeH : y;

		x = x - nMarginW;
		y = y - nMarginH;

		double dLevelX = x / mThumbUnitGapX;
		double dLevelY = y / mThumbUnitGapY;

		pointLevel.x = (int) (dLevelX); // (0-20)
		pointLevel.y = (int) (dLevelY);

		return pointLevel;
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {

		if (null != mEqBalanceListener) {
			mEqBalanceListener.onMotionBegin();
		}

		mCurrentX = event.getX();
		mCurrentY = event.getY();

		mCurrentX = (mCurrentX < mThumbWidth / 2) ? mThumbWidth / 2 : mCurrentX;
		mCurrentY = (mCurrentY < mThumbHeight / 2) ? mThumbHeight / 2
				: mCurrentY;
		mCurrentX = (mCurrentX > getWidth() - mThumbWidth / 2) ? getWidth()
				- mThumbWidth / 2 : mCurrentX;
		mCurrentY = (mCurrentY > getHeight() - mThumbHeight / 2) ? getHeight()
				- mThumbHeight / 2 : mCurrentY;

		int nAction = event.getAction();

		switch (nAction) {
		case MotionEvent.ACTION_DOWN:
			mIsMoveBalance = true;
			break;
		case MotionEvent.ACTION_MOVE:
			break;
		case MotionEvent.ACTION_UP:
		case MotionEvent.ACTION_CANCEL:
			break;
		}

		return true;
	}

	@Override
	protected void onDraw(Canvas canvas) {
		super.onDraw(canvas);

		if (null != mEqBalanceDrag) {
			canvas.setDrawFilter(mDrawFilter);
			mEqBalanceDrag.drawDragThumb(canvas);
		}
	}

	public void setDragMotionBegin() {

		if (null != mEqBalanceListener) {
			if (!mIsMoveBalance) {
				mEqBalanceListener.onMotionBegin();
				mIsMoveBalance = true;
			}
		}
	}

	public void setDragMotionChanged(int x, int y, boolean bUpdate) {
		if (null != mEqBalanceListener) {
			if (mCurrLevel.x != x || mCurrLevel.y != y) {
				mCurrLevel.x = x;
				mCurrLevel.y = y;
				mEqBalanceListener.onMotionChanged(x, y, bUpdate);

			}
		}
	}

	public void setDragMotionFinished() {

		if (null != mEqBalanceListener) {
			mEqBalanceListener.onMotionFinished();
			mIsMoveBalance = false;
		}
	}

	private void updataBalanceView() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.gotoThumbLocation((int) mCurrentX, (int) mCurrentY);
			mEqBalanceDrag.buildDrawParameter();

			invalidate();
		}
	}

	private void initEqBalanceDrag() {

		if (null == mEqBalanceDrag) {

			mThumbUnitGapX = (getWidth() - mThumbWidth)
					/ ((mBalanceDepth - 1)*1.0F);
			mThumbUnitGapY = (getHeight() - mThumbHeight)
					/ ((mBalanceDepth - 1)*1.0F);

			if (mHavePresetValue) {
				mInitBalanceX = getBalanceThumbXY(mTempLevel).x;
				mInitBalanceY = getBalanceThumbXY(mTempLevel).y;
			} else {
				mInitBalanceX = getWidth() / 2;
				mInitBalanceY = getHeight() / 2;
			}

			mCurrentX = mInitBalanceX;
			mCurrentY = mInitBalanceY;

			mEqBalanceDrag = new EqBalanceDrag(this, mThumbBitmap);


			mEqBalanceDrag.setThumbLocation(mInitBalanceX, mInitBalanceY);
			mEqBalanceDrag.buildDrawParameter();
		}
	}

	@Override
	protected void onLayout(boolean changed, int left, int top, int right,
			int bottom) {
		super.onLayout(changed, left, top, right, bottom);

		initEqBalanceDrag();
	}

	public void reset() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			mTempLevel.x = (mBalanceDepth - 1) / 2;
			mTempLevel.y = (mBalanceDepth - 1) / 2;
			Point point = getBalanceThumbXY(mTempLevel);
			mCurrentX = point.x;
			mCurrentY = point.y;
			updataBalanceView();
		}
	}

	
	public void setBalanceLevelStatic(int x, int y){

		Log.e("EqBalanceDrag", "xxxx:"+x + "yyyy:"+y);
		if (x >= 0 && mBalanceDepth > x) {
			if (y >= 0 && mBalanceDepth > y) {

				if (null != mEqBalanceDrag) {
					mEqBalanceDrag.resetBalance();

					mTempLevel.x = x;
					mTempLevel.y = y;

					Point point = getBalanceThumbXY(mTempLevel);
					mCurrentX = point.x;
					mCurrentY = point.y;
					Log.e("EqBalanceDrag", "point.x:"+point.x + "  point.y:"+point.y);
				}else {

					mTempLevel.x = x;
					mTempLevel.y = y;

					mHavePresetValue = true; 
				}
			}
		}
		if(null != mEqBalanceDrag){
			mEqBalanceDrag.setThumbMatrix(mCurrentX, mCurrentY);
			invalidate();
		}
	}
	
	public void setBalanceLevel(int x, int y) {
		if (x >= 0 && mBalanceDepth > x) {
			if (y >= 0 && mBalanceDepth > y) {

				if (null != mEqBalanceDrag) {
					mEqBalanceDrag.resetBalance();

					mTempLevel.x = x;
					mTempLevel.y = y;

					Point point = getBalanceThumbXY(mTempLevel);
					mCurrentX = point.x;
					mCurrentY = point.y;
				} else {

					mTempLevel.x = x;
					mTempLevel.y = y;

					mHavePresetValue = true; 
				}
			}
		}
		updataBalanceView();
	}

	public void moveLeft() {

		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.x > 0) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);
				mTempLevel.x -= 1;
				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveRight() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.x < (mBalanceDepth - 1)) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);
				mTempLevel.x += 1;
				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveFront() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y > 0) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);
				mTempLevel.y -= 1;
				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveRear() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y < (mBalanceDepth - 1)) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);
				mTempLevel.y += 1;
				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveFrontLeft() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y > 0 || mCurrLevel.x > 0) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);

				if (mCurrLevel.y > 0) {
					mTempLevel.y -= 1;
				}
				if (mCurrLevel.x > 0) {
					mTempLevel.x -= 1;
				}

				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveFrontRight() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y > 0
					|| mCurrLevel.x < (mBalanceDepth - 1)) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);

				if (mCurrLevel.y > 0) {
					mTempLevel.y -= 1;
				}
				if (mCurrLevel.x < (mBalanceDepth - 1)) {
					mTempLevel.x += 1;
				}

				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveRearLeft() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y < (mBalanceDepth - 1)
					|| mCurrLevel.x > 0) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);

				if (mCurrLevel.y < (mBalanceDepth - 1)) {
					mTempLevel.y += 1;
				}
				if (mCurrLevel.x > 0) {
					mTempLevel.x -= 1;
				}

				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}

	public void moveRearRight() {
		if (null != mEqBalanceDrag) {
			mEqBalanceDrag.resetBalance();

			if (mCurrLevel.y < (mBalanceDepth - 1)
					|| mCurrLevel.x < (mBalanceDepth - 1)) {

				mTempLevel.set(mCurrLevel.x, mCurrLevel.y);

				if (mCurrLevel.y < (mBalanceDepth - 1)) {
					mTempLevel.y += 1;
				}
				if (mCurrLevel.x < (mBalanceDepth - 1)) {
					mTempLevel.x += 1;
				}

				Point point = getBalanceThumbXY(mTempLevel);
				mCurrentX = point.x;
				mCurrentY = point.y;
				updataBalanceView();
			}
		}
	}


	public Point getCurrentLevel() {
		return mCurrLevel;
	}

	public void recycle() {
		if ((mThumbBitmap != null) && (!mThumbBitmap.isRecycled())) {
			mThumbBitmap.recycle();
		}

		if (mEqBalanceDrag != null) {
			mEqBalanceDrag.recycle();
		}
	}

	@SuppressLint("HandlerLeak")
	private class RedrawHandle extends Handler {

		public static final int WM_UPDATE_BALANCE = 200;

		public void handleMessage(Message message) {
			super.handleMessage(message);

			switch (message.what) {
			case WM_UPDATE_BALANCE:
				EqBalanceView.this.updataBalanceView();
				break;
			default:
				break;
			}
		}
	}
}
