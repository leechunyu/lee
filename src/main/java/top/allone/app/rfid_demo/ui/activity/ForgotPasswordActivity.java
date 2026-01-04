package top.allone.app.rfid_demo.ui.activity;

import android.view.LayoutInflater;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.databinding.ActivityForgotPasswordBinding;


public class ForgotPasswordActivity extends BaseActivity<ActivityForgotPasswordBinding> {
    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_forgot_password;
    }

    @Override
    protected ActivityForgotPasswordBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityForgotPasswordBinding.inflate(inflater);
    }
}
