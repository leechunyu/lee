package top.allone.app.rfid_demo.ui.activity;

import android.content.Intent;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;

import java.util.HashMap;
import java.util.Map;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.base.BaseActivity;
import top.allone.app.rfid_demo.common.Constants;
import top.allone.app.rfid_demo.common.MyUrl;
import top.allone.app.rfid_demo.databinding.ActivityLoginBinding;
import top.allone.app.rfid_demo.utils.LanguageManager;
import top.allone.app.rfid_demo.utils.baseutils.ToastUtils;
import top.allone.app.mylibrary.Config;
import top.allone.app.mylibrary.util.AesUtil;
import top.allone.app.mylibrary.util.AndroidUtil;
import top.allone.app.mylibrary.util.JsonUtil;
import top.allone.app.mylibrary.util.LogUtil;
import top.allone.app.mylibrary.util.SpUtil;
import top.allone.app.mylibrary.util.http.HttpMode;
import top.allone.app.mylibrary.util.http.HttpResObj;
import top.allone.app.mylibrary.util.http.HttpSender;
import top.allone.app.mylibrary.util.http.callback.StringCallback;

public class LoginActivity extends BaseActivity<ActivityLoginBinding> {
    private LanguageManager languageManager;

    private top.allone.app.demo.base.database.DatabaseManager databaseManager;

    @Override
    public int setLayoutresourceid() {
        return R.layout.activity_login;
    }

    @Override
    protected ActivityLoginBinding inflateViewBinding(LayoutInflater inflater) {
        return ActivityLoginBinding.inflate(inflater);
    }

    @Override
    public void init() {
        super.init();
        databaseManager = top.allone.app.demo.base.database.DatabaseManager.getInstance(this);
        // 强制使用从左到右的布局方向
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }

        languageManager = LanguageManager.getInstance(this);

        setupListeners();
        setupLanguageSpinner();
        updateTextAlignment();
        autoLogin();
    }

    private void autoLogin() {
        if (StrUtil.isNotEmpty(SpUtil.get(Config.LOGIN_NAME)) && StrUtil.isNotEmpty(SpUtil.get(Config.LOGIN_PWD))) {
            binding.etPhone.setText(SpUtil.get(Config.LOGIN_NAME));
            binding.etPassword.setText(SpUtil.get(Config.LOGIN_PWD));
            performLogin();
        }
    }


    /**
     * 设置事件监听器
     * 为按钮、链接等组件设置点击事件处理
     */
    private void setupListeners() {
        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }


        });

        binding.tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                AndroidUtil.intentAct(LoginActivity.this, ForgotPasswordActivity.class);
            }
        });

        binding.spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String languageCode = languageManager.getLanguageCodeFromPosition(position);
                if (!languageCode.equals(languageManager.getLanguage())) {
                    languageManager.setLanguage(languageCode);
                    recreateActivity();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /**
     * 配置语言选择器
     * 设置当前选中的语言选项
     */
    private void setupLanguageSpinner() {
        int currentPosition = languageManager.getLanguagePosition();
        binding.spinnerLanguage.setSelection(currentPosition, false);
    }

    /**
     * 重新创建Activity
     * 用于语言切换后刷新界面
     */
    private void recreateActivity() {
        ToastUtils.showToast(getString(R.string.language_changed));
        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }

    private void performLogin() {
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // 输入内容验证
        if (phone.isEmpty()) {
//            binding.etPhone.setError(getString(R.string.phone_required));
            ToastUtils.showToast(getString(R.string.phone_required));
            return;
        }

        if (password.isEmpty()) {
            ToastUtils.showToast(getString(R.string.password_required));
//            binding.etPassword.setError(getString(R.string.password_required));
            return;
        }
        String encryptedPassword = AesUtil.encrypt(password).trim();

        LogUtil.d("LoginActivity: encrypted password， " + encryptedPassword);
        if (encryptedPassword == null) {
            ToastUtils.showToast("Password encryption failed");
            return;
        }

        Map<String, String> params = new HashMap<>();
        params.put("username", phone);
        params.put("randomStr", "blockPuzzle");
        params.put("grant_type", "password");
        params.put("scope", "server");
        params.put("type", "5");
        params.put("password", encryptedPassword);

        showLoading(getString(R.string.dialog_data), false);
        HttpSender.getInstance()
                .setUrl(MyUrl.login)
                .setObj(params)
                .setHttpMode(HttpMode.POST)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;

                        HttpResObj obj = JsonUtil.json2Bean(response, HttpResObj.class);
                        if (ObjectUtil.isNotEmpty(obj.getLoginEntity())) {
                            SpUtil.put(Config.LOGIN_DATA, JsonUtil.toJson(obj.getLoginEntity()));
                            SpUtil.put(Config.LOGIN_NAME, phone);
                            SpUtil.put(Config.LOGIN_PWD, password);

                            getMerchantInfo();
                        }


                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                        hideLoading();
                    }


                }).send();


    }


    public void getMerchantInfo() {
        HttpSender.getInstance()
                .setUrl(MyUrl.handeldInfo)
                .setHttpMode(HttpMode.GET)
                .setCallback(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        super.onResponse(response);
                        LogUtil.e("获取的数据：" + response);
                        if (StrUtil.isBlank(response)) return;
//                        HandeldInfoBean infoBean = JsonUtil.json2Bean(response, HandeldInfoBean.class);

                        SpUtil.put(Constants.MERCHANT_INFO, response);

                        AndroidUtil.intentAct(LoginActivity.this, HomeActivity.class);
                        finish();

                    }

                    @Override
                    public void onAfter() {
                        super.onAfter();
                        LogUtil.e("获取的数据：" + "onAfter");
                    }


                }).send();
    }

    /**
     * 更新文本对齐方式
     * 根据当前语言调整文本显示方向（RTL/LTR）
     */
    private void updateTextAlignment() {
        if (languageManager.isRTL()) {
            // 为阿拉伯语设置从右到左对齐
            binding.tvForgotPassword.setGravity(Gravity.END);
        } else {
            // 为其他语言设置从左到右对齐
            binding.tvForgotPassword.setGravity(Gravity.START);
        }
    }
}
