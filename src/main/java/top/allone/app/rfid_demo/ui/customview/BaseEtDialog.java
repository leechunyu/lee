package top.allone.app.rfid_demo.ui.customview;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;


import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.common.Constants;
import top.allone.app.rfid_demo.utils.baseutils.CommoUtil;
import top.allone.app.mylibrary.util.SpUtil;


public class BaseEtDialog extends Dialog implements View.OnClickListener {
    //在构造方法里提前加载了样式
    private Context context;//上下文
    private int layoutResID;//布局文件id
    private int[] listenedItem;//监听的控件id
    private boolean isCanceledOnTouchOutside;
    private EditText editText;
    private TextView textView;
    private Boolean isText = false;//输入框输入方式文本或数字

    private String phone, title, hint;

    public BaseEtDialog(Context context, boolean isCanceledOnTouchOutside) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_et;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_ok, R.id.dialog_ios_bt_cancel};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
    }

    public BaseEtDialog(Context context, boolean isCanceledOnTouchOutside, String title, String hint) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_et;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_ok, R.id.dialog_ios_bt_cancel};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.title = title;
        this.hint = hint;
    }

    public BaseEtDialog(Context context, boolean isCanceledOnTouchOutside, String title, String hint, Boolean isText) {
        super(context, R.style.waybillDialog);//加载dialog的样式
        this.context = context;
        this.layoutResID = R.layout.dialog_ios_et;
        this.listenedItem = new int[]{R.id.dialog_ios_bt_ok, R.id.dialog_ios_bt_cancel};
        this.isCanceledOnTouchOutside = isCanceledOnTouchOutside;
        this.title = title;
        this.hint = hint;
        this.isText = isText;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //提前设置Dialog的一些样式
        Window dialogWindow = getWindow();
        dialogWindow.setGravity(Gravity.CENTER);//设置dialog显示居中
        //dialogWindow.setWindowAnimations();设置动画效果
        setContentView(layoutResID);


        WindowManager windowManager = ((Activity) context).getWindowManager();
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        DisplayMetrics dm = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(dm);
//        // 设置高度和宽度
        lp.width = (int) (dm.widthPixels * 0.8);
        getWindow().setAttributes(lp);

        editText = findViewById(R.id.dialog_ios_et_et);
        textView = findViewById(R.id.dialog_ios_et_tv_title);


        if (isText) {
            editText.setInputType(InputType.TYPE_CLASS_TEXT);
            String s = SpUtil.get(Constants.WEB, "");
            editText.setText(s);
        }

        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();

        if (!CommoUtil.isNull(title)) {
            textView.setText(title);
        }
        if (!CommoUtil.isNull(hint)) {
//            editText.setHint(hint);
//            editText.setMaxEms();
        }


//        //弹出键盘
//        InputMethodManager imm = (InputMethodManager) context
//                .getSystemService(Context.INPUT_METHOD_SERVICE);
//        imm.showSoftInput(editText, 0);


        //点击外部Dialog消失
        setCanceledOnTouchOutside(isCanceledOnTouchOutside);
        //遍历控件id添加点击注册
        for (int id : listenedItem) {
            findViewById(id).setOnClickListener(this);
        }
    }

    private OnCenterItemClickListener listener;
    private OnEtViewListener etlistener;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public interface OnCenterItemClickListener {
        void onCenterItemClick(BaseEtDialog dialog, View view);
    }

    public interface OnEtViewListener {
        void onEtViewFinish(String etCode);
    }

    public void setOnCenterItemClickListener(OnCenterItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnEtViewListener(OnEtViewListener etlistener) {
        this.etlistener = etlistener;
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.dialog_ios_bt_ok) {
            if (editText.getText() == null || CommoUtil.isEtNull(editText)) {
                return;
            }
            etlistener.onEtViewFinish(editText.getText().toString());
            dismiss();
        } else if (id == R.id.dialog_ios_bt_cancel) {
            dismiss();
        }
//        listener.onCenterItemClick(this, v);
    }

}