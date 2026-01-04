package top.allone.app.rfid_demo.ui.customview;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.StyleSpan;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import top.allone.app.rfid_demo.R;


public class TSIosDialog extends Dialog implements View.OnClickListener {
    //在构造方法里提前加载了样式
    private Context context;//上下文
    private int layoutResID;//布局文件id
    private int[] listenedItem;//监听的控件id
    private boolean isCanceledOnTouchOutside;
    private TextView textView, tvLeft, tvRight, tvTittle;
    private LinearLayout llLeft, llRight;
    private String contentText, leftText = "取消", rightText = "确定", tittle = "提示", leftColor, rightColor;
    private SpannableString spannableString = null;
    Boolean isGone = false;


    public TSIosDialog(Context context, boolean isCanceledOnTouchOutside, String contentText) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_comment;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_cancel, R.id.dialog_ios_bt_ok};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.contentText = contentText;
    }


    public TSIosDialog(Context context, boolean isCanceledOnTouchOutside, String contentText, int start, int end) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_comment;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_cancel, R.id.dialog_ios_bt_ok};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.contentText = contentText;
        spannableString = new SpannableString(contentText);
        StyleSpan styleSpan_B = new StyleSpan(Typeface.BOLD);
        spannableString.setSpan(styleSpan_B, start, end, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
    }

    public TSIosDialog(Context context, boolean isCanceledOnTouchOutside, String contentText, String leftText, String rightText, String tittle) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_comment;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_cancel, R.id.dialog_ios_bt_ok};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.contentText = contentText;
        this.tittle = tittle;
        this.rightText = rightText;
        this.leftText = leftText;
    }

    public TSIosDialog(Context context, boolean isCanceledOnTouchOutside, String contentText, String leftText, String tittle) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_susses_comment;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_cancel, R.id.dialog_ios_bt_ok};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.contentText = contentText;
        this.tittle = tittle;
        this.leftText = leftText;
    }


    public void setContext(String contentText) {
        this.contentText = contentText;
    }

    public void setLeftText(String contentText) {
        leftText = contentText;
    }

    public void setRightText(String contentText) {
        rightText = contentText;
    }

    public void setLeftGone(Boolean isGone) {
        this.isGone = isGone;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //提前设置Dialog的一些样式
        Window dialogWindow = getWindow();
        dialogWindow.setGravity(Gravity.CENTER);//设置dialog显示居中
        //dialogWindow.setWindowAnimations();设置动画效果
        setContentView(layoutResID);

        if (spannableString != null) {
            WindowManager windowManager = ((Activity) context).getWindowManager();
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            DisplayMetrics dm = new DisplayMetrics();
            windowManager.getDefaultDisplay().getMetrics(dm);
            // 设置高度和宽度
            lp.height = (int) (dm.heightPixels * 0.5);
//            lp.width = (int) (dm.widthPixels * 0.8);
            getWindow().setAttributes(lp);
        }

        //点击外部Dialog消失
        setCanceledOnTouchOutside(isCanceledOnTouchOutside);
        setCancelable(isCanceledOnTouchOutside);
        //遍历控件id添加点击注册
        for (int id : listenedItem) {
            findViewById(id).setOnClickListener(this);
        }

        textView = findViewById(R.id.dialog_ios_tv_content);
        tvLeft = findViewById(R.id.dialog_ios_bt_cancel);
        tvRight = findViewById(R.id.dialog_ios_bt_ok);
        llLeft = findViewById(R.id.dialog_ios_ll_cancel);
        llRight = findViewById(R.id.dialog_ios_ll_ok);
        tvTittle = findViewById(R.id.dialog_ios_tittle);
        tvLeft.setText(leftText);
        tvRight.setText(rightText);
        tvTittle.setText(tittle);

        textView.setMovementMethod(LinkMovementMethod.getInstance());


        if (leftColor != null && !leftColor.isEmpty()) {
            tvLeft.setTextColor(Color.parseColor(leftColor));
        }
        if (rightColor != null && !rightColor.isEmpty()) {
            tvRight.setTextColor(Color.parseColor(rightColor));
        }
        if (isGone && llLeft != null) {
            llLeft.setVisibility(View.GONE);
        }
        if (spannableString != null) {
            textView.setText(spannableString);
        } else {
            textView.setText(contentText);
        }


    }

    private OnCenterItemClickListener listener;

    public void setLeftColor(String leftColor) {
        this.leftColor = leftColor;
    }

    public void setRightColor(String rightColor) {
        this.rightColor = rightColor;
    }

    public interface OnCenterItemClickListener {
        void onCenterItemClick(TSIosDialog dialog, View view);
    }

    //很明显我们要在这里面写个接口，然后添加一个方法
    public void setOnCenterItemClickListener(OnCenterItemClickListener listener) {
        this.listener = listener;
    }


    @Override
    public void onClick(View v) {
        dismiss();//注意：我在这里加了这句话，表示只要按任何一个控件的id,弹窗都会消失，不管是确定还是取消。
        if (listener != null) {
            listener.onCenterItemClick(this, v);
        }
    }
}