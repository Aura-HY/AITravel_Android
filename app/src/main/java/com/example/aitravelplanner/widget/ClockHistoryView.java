package com.example.aitravelplanner.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.example.aitravelplanner.R;
import com.example.aitravelplanner.model.ClockHistoryItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 时钟风格历史记录可视化组件
 * 将用户的问答记录以时钟刻度的形式展示
 */
public class ClockHistoryView extends View {

    private static final String TAG = "ClockHistoryView";

    // 画笔
    private Paint circlePaint;          // 时钟外圈
    private Paint innerCirclePaint;     // 时钟内圈
    private Paint tickPaint;            // 刻度线
    private Paint hourTickPaint;        // 小时刻度
    private Paint centerPaint;          // 中心点
    private Paint hourHandPaint;        // 时针
    private Paint minuteHandPaint;      // 分针
    private Paint secondHandPaint;      // 秒针
    private Paint recordPaint;          // 记录点
    private Paint recordTextPaint;      // 记录文字
    private Paint emptyTextPaint;       // 空状态文字

    // 尺寸
    private float centerX, centerY;
    private float radius;
    private float innerRadius;

    // 数据
    private List<ClockHistoryItem> historyItems = new ArrayList<>();
    private OnRecordClickListener recordClickListener;

    // 点击检测
    private float[] recordPositions;    // 记录点位置
    private int touchedIndex = -1;

    public ClockHistoryView(Context context) {
        super(context);
        init();
    }

    public ClockHistoryView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ClockHistoryView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // 初始化画笔
        circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setStyle(Paint.Style.STROKE);
        circlePaint.setStrokeWidth(dpToPx(3));
        circlePaint.setColor(getResources().getColor(R.color.primary));

        innerCirclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerCirclePaint.setStyle(Paint.Style.STROKE);
        innerCirclePaint.setStrokeWidth(dpToPx(1));
        innerCirclePaint.setColor(getResources().getColor(R.color.border));

        tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setStrokeWidth(dpToPx(1));
        tickPaint.setColor(getResources().getColor(R.color.text_hint));

        hourTickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hourTickPaint.setStyle(Paint.Style.STROKE);
        hourTickPaint.setStrokeWidth(dpToPx(2));
        hourTickPaint.setColor(getResources().getColor(R.color.text_secondary));

        centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerPaint.setStyle(Paint.Style.FILL);
        centerPaint.setColor(getResources().getColor(R.color.primary));

        hourHandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hourHandPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        hourHandPaint.setStrokeWidth(dpToPx(4));
        hourHandPaint.setColor(getResources().getColor(R.color.text_primary));
        hourHandPaint.setStrokeCap(Paint.Cap.ROUND);

        minuteHandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        minuteHandPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        minuteHandPaint.setStrokeWidth(dpToPx(3));
        minuteHandPaint.setColor(getResources().getColor(R.color.text_secondary));
        minuteHandPaint.setStrokeCap(Paint.Cap.ROUND);

        secondHandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        secondHandPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        secondHandPaint.setStrokeWidth(dpToPx(1));
        secondHandPaint.setColor(getResources().getColor(R.color.secondary));
        secondHandPaint.setStrokeCap(Paint.Cap.ROUND);

        recordPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        recordPaint.setStyle(Paint.Style.FILL);
        recordPaint.setColor(getResources().getColor(R.color.primary));

        recordTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        recordTextPaint.setTextSize(dpToPx(10));
        recordTextPaint.setColor(getResources().getColor(R.color.text_primary));

        emptyTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyTextPaint.setTextSize(dpToPx(14));
        emptyTextPaint.setColor(getResources().getColor(R.color.text_secondary));
        emptyTextPaint.setTextAlign(Paint.Align.CENTER);

        setWillNotDraw(false);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Math.min(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec));
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        centerX = w / 2f;
        centerY = h / 2f;
        radius = Math.min(w, h) / 2f - dpToPx(40);
        innerRadius = radius - dpToPx(20);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 绘制时钟外圈
        canvas.drawCircle(centerX, centerY, radius, circlePaint);

        // 绘制内圈
        canvas.drawCircle(centerX, centerY, innerRadius, innerCirclePaint);

        // 绘制刻度
        drawTicks(canvas);

        // 绘制指针（当前时间）
        drawHands(canvas);

        // 绘制中心点
        canvas.drawCircle(centerX, centerY, dpToPx(6), centerPaint);

        // 绘制历史记录点
        if (!historyItems.isEmpty()) {
            drawHistoryRecords(canvas);
        } else {
            // 空状态
            canvas.drawText("暂无历史记录", centerX, centerY + dpToPx(40), emptyTextPaint);
        }
    }

    /**
     * 绘制刻度
     */
    private void drawTicks(Canvas canvas) {
        for (int i = 0; i < 60; i++) {
            float angle = (float) (i * 6 * Math.PI / 180);
            float startX, startY, endX, endY;

            if (i % 5 == 0) {
                // 小时刻度（较粗较长）
                startX = (float) (centerX + (radius - dpToPx(15)) * Math.sin(angle));
                startY = (float) (centerY - (radius - dpToPx(15)) * Math.cos(angle));
                endX = (float) (centerX + radius * Math.sin(angle));
                endY = (float) (centerY - radius * Math.cos(angle));
                canvas.drawLine(startX, startY, endX, endY, hourTickPaint);
            } else {
                // 分钟刻度
                startX = (float) (centerX + (radius - dpToPx(8)) * Math.sin(angle));
                startY = (float) (centerY - (radius - dpToPx(8)) * Math.cos(angle));
                endX = (float) (centerX + radius * Math.sin(angle));
                endY = (float) (centerY - radius * Math.cos(angle));
                canvas.drawLine(startX, startY, endX, endY, tickPaint);
            }
        }

        // 绘制小时数字
        Paint numberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        numberPaint.setTextSize(dpToPx(12));
        numberPaint.setColor(getResources().getColor(R.color.text_secondary));
        numberPaint.setTextAlign(Paint.Align.CENTER);

        for (int i = 1; i <= 12; i++) {
            float angle = (float) ((i * 30 - 90) * Math.PI / 180);
            float x = (float) (centerX + (radius - dpToPx(28)) * Math.cos(angle));
            float y = (float) (centerY + (radius - dpToPx(28)) * Math.sin(angle));
            canvas.drawText(String.valueOf(i), x, y + dpToPx(4), numberPaint);
        }
    }

    /**
     * 绘制指针（显示当前时间）
     */
    private void drawHands(Canvas canvas) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);

        // 时针
        float hourAngle = (hour + minute / 60f) * 30 - 90;
        drawHand(canvas, hourAngle, innerRadius * 0.5f, hourHandPaint);

        // 分针
        float minuteAngle = (minute + second / 60f) * 6 - 90;
        drawHand(canvas, minuteAngle, innerRadius * 0.7f, minuteHandPaint);

        // 秒针
        float secondAngle = second * 6 - 90;
        drawHand(canvas, secondAngle, innerRadius * 0.85f, secondHandPaint);
    }

    /**
     * 绘制单个指针
     */
    private void drawHand(Canvas canvas, float angleDegrees, float length, Paint paint) {
        double angle = Math.toRadians(angleDegrees);
        float endX = (float) (centerX + length * Math.cos(angle));
        float endY = (float) (centerY + length * Math.sin(angle));
        canvas.drawLine(centerX, centerY, endX, endY, paint);
    }

    /**
     * 绘制历史记录点
     */
    private void drawHistoryRecords(Canvas canvas) {
        recordPositions = new float[historyItems.size() * 2];

        for (int i = 0; i < historyItems.size(); i++) {
            ClockHistoryItem item = historyItems.get(i);

            // 根据时间计算角度
            float angle = calculateAngleFromTime(item.getHour(), item.getMinute());

            // 计算位置（在内圈和外圈之间）
            float recordRadius = radius - dpToPx(35);
            float x = (float) (centerX + recordRadius * Math.sin(angle));
            float y = (float) (centerY - recordRadius * Math.cos(angle));

            recordPositions[i * 2] = x;
            recordPositions[i * 2 + 1] = y;

            // 根据类型设置颜色
            int color;
            switch (item.getType()) {
                case TRAVEL_PLAN:
                    color = getResources().getColor(R.color.primary);
                    break;
                case WEATHER_QUERY:
                    color = getResources().getColor(R.color.info);
                    break;
                default:
                    color = getResources().getColor(R.color.secondary);
            }

            // 绘制记录点（高亮显示触摸的点）
            float pointRadius = (i == touchedIndex) ? dpToPx(10) : dpToPx(7);
            recordPaint.setColor(color);
            recordPaint.setAlpha((i == touchedIndex) ? 255 : 180);
            canvas.drawCircle(x, y, pointRadius, recordPaint);

            // 绘制小圆点中心（白色）
            Paint innerDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            innerDotPaint.setStyle(Paint.Style.FILL);
            innerDotPaint.setColor(Color.WHITE);
            canvas.drawCircle(x, y, dpToPx(3), innerDotPaint);

            // 绘制简短文字（只显示前4个字符）
            String shortText = item.getShortText();
            if (shortText != null && !shortText.isEmpty()) {
                // 文字位置在记录点外侧
                float textRadius = radius + dpToPx(15);
                float textX = (float) (centerX + textRadius * Math.sin(angle));
                float textY = (float) (centerY - textRadius * Math.cos(angle));

                // 根据位置调整文字对齐
                recordTextPaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(shortText, textX, textY + dpToPx(4), recordTextPaint);
            }
        }
    }

    /**
     * 根据时间计算角度
     */
    private float calculateAngleFromTime(int hour, int minute) {
        // 将时间映射到时钟角度（12小时制）
        float totalMinutes = (hour % 12) * 60 + minute;
        float totalMinutesInDay = 12 * 60;
        return (float) ((totalMinutes / totalMinutesInDay) * 2 * Math.PI);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                int touched = findTouchedRecord(event.getX(), event.getY());
                if (touched != touchedIndex) {
                    touchedIndex = touched;
                    invalidate();
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (touchedIndex >= 0 && touchedIndex < historyItems.size() && recordClickListener != null) {
                    recordClickListener.onRecordClick(historyItems.get(touchedIndex), touchedIndex);
                }
                touchedIndex = -1;
                invalidate();
                return true;

            case MotionEvent.ACTION_CANCEL:
                touchedIndex = -1;
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    /**
     * 查找触摸的记录点
     */
    private int findTouchedRecord(float x, float y) {
        if (recordPositions == null) return -1;

        float touchRadius = dpToPx(20); // 触摸检测半径

        for (int i = 0; i < historyItems.size(); i++) {
            float recordX = recordPositions[i * 2];
            float recordY = recordPositions[i * 2 + 1];

            float distance = (float) Math.sqrt((x - recordX) * (x - recordX) + (y - recordY) * (y - recordY));
            if (distance <= touchRadius) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 设置历史记录数据
     */
    public void setHistoryItems(List<ClockHistoryItem> items) {
        this.historyItems = items != null ? items : new ArrayList<>();
        touchedIndex = -1;
        invalidate();
    }

    /**
     * 设置记录点击监听器
     */
    public void setOnRecordClickListener(OnRecordClickListener listener) {
        this.recordClickListener = listener;
    }

    /**
     * 记录点击监听接口
     */
    public interface OnRecordClickListener {
        void onRecordClick(ClockHistoryItem item, int position);
    }

    /**
     * dp转px
     */
    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
