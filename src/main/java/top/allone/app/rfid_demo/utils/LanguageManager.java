package top.allone.app.rfid_demo.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.DisplayMetrics;

import java.util.Locale;

public class LanguageManager {

    // ==================== 常量定义 ====================
    /**
     * SharedPreferences文件名
     */
    private static final String LANGUAGE_PREFS = "language_prefs";

    /**
     * 语言设置存储key
     */
    private static final String LANGUAGE_KEY = "selected_language";

    /**
     * 英文语言代码
     */
    public static final String ENGLISH = "en";

    /**
     * 中文语言代码
     */
    public static final String CHINESE = "zh";

    /**
     * 阿拉伯语言代码
     */
    public static final String ARABIC = "ar";

    // ==================== 成员变量 ====================
    /**
     * 单例实例
     */
    private static LanguageManager instance;

    /**
     * SharedPreferences存储对象
     */
    private SharedPreferences preferences;

    /**
     * 私有构造函数
     * 初始化SharedPreferences存储
     *
     * @param context 上下文对象
     */
    private LanguageManager(Context context) {
        preferences = context.getSharedPreferences(LANGUAGE_PREFS, Context.MODE_PRIVATE);
    }

    /**
     * 获取单例实例
     * 使用单例模式确保全局只有一个语言管理器
     *
     * @param context 上下文对象
     * @return LanguageManager单例
     */
    public static LanguageManager getInstance(Context context) {
        if (instance == null) {
            instance = new LanguageManager(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * 设置应用语言
     * 将用户选择的语言保存到本地存储
     *
     * @param languageCode 语言代码（en/zh/ar）
     */
    public void setLanguage(String languageCode) {
        preferences.edit().putString(LANGUAGE_KEY, languageCode).apply();
    }

    /**
     * 获取当前设置的语言
     * 从本地存储中读取用户设置的语言，默认为英文
     *
     * @return 语言代码
     */
    public String getLanguage() {
        return preferences.getString(LANGUAGE_KEY, ENGLISH);
    }

    /**
     * 应用语言设置到指定上下文
     * 更新资源配置，使新的语言设置生效
     *
     * @param context 需要应用语言的上下文
     */
    public void applyLanguage(Context context) {
        String languageCode = getLanguage();
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLocale(locale);
        } else {
            config.locale = locale;
        }

        resources.updateConfiguration(config, displayMetrics);
    }

    /**
     * 创建带有指定语言的上下文
     * 为不同 Android 版本提供兼容的语言切换实现
     *
     * @param context 原始上下文
     * @return 应用了语言设置的新上下文
     */
    public Context createLanguageContext(Context context) {
        String languageCode = getLanguage();
        Locale locale = new Locale(languageCode);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            Configuration config = new Configuration(context.getResources().getConfiguration());
            config.setLocale(locale);

            return context.createConfigurationContext(config);
        } else {
            Resources resources = context.getResources();
            Configuration config = resources.getConfiguration();
            config.locale = locale;
            resources.updateConfiguration(config, resources.getDisplayMetrics());
            return context;
        }
    }

    /**
     * 获取当前语言在选择器中的位置
     * 用于设置 Spinner 的选中状态
     *
     * @return 语言位置索引（0:英文, 1:中文, 2:阿拉伯语）
     */
    public int getLanguagePosition() {
        String language = getLanguage();
        switch (language) {
            case ENGLISH:
                return 0;
            case CHINESE:
                return 1;
            case ARABIC:
                return 2;
            default:
                return 0;
        }
    }

    /**
     * 根据位置获取语言代码
     * 将 Spinner 选中的位置转换为语言代码
     *
     * @param position 选择器位置
     * @return 对应的语言代码
     */
    public String getLanguageCodeFromPosition(int position) {
        switch (position) {
            case 0:
                return ENGLISH;
            case 1:
                return CHINESE;
            case 2:
                return ARABIC;
            default:
                return ENGLISH;
        }
    }

    /**
     * 判断当前语言是否为从右到左的语言
     * 主要用于判断阿拉伯语，以调整UI布局
     *
     * @return true 如果是 RTL 语言（阿拉伯语）
     */
    public boolean isRTL() {
        return getLanguage().equals(ARABIC);
    }
}