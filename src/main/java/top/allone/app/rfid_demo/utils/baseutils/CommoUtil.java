package top.allone.app.rfid_demo.utils.baseutils;


import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.RoundingMode;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class CommoUtil {


    private static long lastClickTime;

    /**
     * 防连点
     * 多次点击1S/1次
     *
     * @return
     */
    public static boolean isFastDoubleClick() {
        long time = System.currentTimeMillis();
        long timeD = time - lastClickTime;
        if (0 < timeD && timeD < 1000) {
            return true;
        }
        lastClickTime = time;
        return false;
    }

    /**
     * 防连点
     * 多次点击1S/2次
     *
     * @return
     */
    public static boolean isFastDouble2Click() {
        long time = System.currentTimeMillis();
        long timeD = time - lastClickTime;
        if (0 < timeD && timeD < 500) {
            return true;
        }
        lastClickTime = time;
        return false;
    }

    /**
     * 32位MD5加密
     *
     * @param content -- 待加密内容
     * @return
     */
    public static String md5Decode32(String content) {
        byte[] hash;
        try {
            hash = MessageDigest.getInstance("MD5").digest(content.getBytes("UTF-8"));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("NoSuchAlgorithmException", e);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("UnsupportedEncodingException", e);
        }
        //对生成的16字节数组进行补零操作
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            if ((b & 0xFF) < 0x10) {
                hex.append("0");
            }
            hex.append(Integer.toHexString(b & 0xFF));
        }
        return hex.toString();
    }

    public static String noNull(String s) {
        if (null == s || s.isEmpty()) {
            s = "  ";
        }
        return s;
    }

    public static String noEditNull(EditText et) {
        String s;
        if (null == et.getText() || et.getText().toString().isEmpty()) {
            s = "  ";
        } else {
            s = et.getText().toString();
        }
        return s;
    }

    /**
     * 是否包含特殊字符
     *
     * @param str
     * @return
     */
    public static boolean isSpecialChar(String str) {
        String regEx = "[ _`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * 判断字符串是否仅含有数字和字母
     *
     * @param str
     * @return
     */
    public static boolean isLetterDigit(String str) {
        String regex = "^[a-z0-9A-Z]+$";
        return str.matches(regex) && !isLetternum(str) && !isLetterzz(str);
    }

    /**
     * 判断字符串是否仅含有数字
     *
     * @param str
     * @return
     */
    public static boolean isLetternum(String str) {
        String regex = "[0-9]+";
        return str.matches(regex);
    }

    /**
     * 判断字符串是否仅含有字母
     *
     * @param str
     * @return
     */
    public static boolean isLetterzz(String str) {
        String regex = "[a-zA-Z]+";
        return str.matches(regex);
    }

    /**
     * 判断字符串是否为中文
     *
     * @param name
     * @return
     */
    public static boolean checkName(String name) {
        int n = 0;
        for (int i = 0; i < name.length(); i++) {
            n = (int) name.charAt(i);
            if (!(19968 <= n && n < 40869)) {
                return false;
            }
        }
        return name.length() >= 2 && name.length() <= 6;
    }

    public static boolean checkChinese(String name) {
        int n = 0;
        for (int i = 0; i < name.length(); i++) {
            n = (int) name.charAt(i);
            if (!(19968 <= n && n < 40869)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是否是手机号
     *
     * @param mobiles
     * @return
     */
    public static boolean isMobile(String mobiles) {
//        String regEx = "^1(3|5|7|8|4)\\d{9}";
//        Pattern p = Pattern.compile(regEx);
//        Matcher m = p.matcher(mobiles);

        return mobiles.length() == 11;
    }


    /**
     * 检查手机上是否安装了指定的软件
     *
     * @param context
     * @param packageName：应用包名
     * @return
     */
    public static boolean isAvilible(Context context, String packageName) {
        //获取packagemanager
        final PackageManager packageManager = context.getPackageManager();
        //获取所有已安装程序的包信息
        List<PackageInfo> packageInfos = packageManager.getInstalledPackages(0);
        //用于存储所有已安装程序的包名
        List<String> packageNames = new ArrayList<String>();
        //从pinfo中将包名字逐一取出，压入pName list中
        if (packageInfos != null) {
            for (int i = 0; i < packageInfos.size(); i++) {
                String packName = packageInfos.get(i).packageName;
                packageNames.add(packName);
            }
        }
        //判断packageNames中是否有目标程序的包名，有TRUE，没有FALSE
        return packageNames.contains(packageName);
    }

    public static String twoDouble(double ss) {
        return String.format("%.2f", ss);
    }

    /**
     * 传入字符6位数用W显示
     *
     * @return
     */
    public static String chanceW(long number) {
        String blueScore = String.valueOf(number);
        if (!blueScore.isEmpty() && blueScore.length() >= 6) {
////                   财富值6位数用W显示
            DecimalFormat format = new DecimalFormat(".0");//构造方法的字符格式这里如果小数不足2位,会以0补足.
            format.setRoundingMode(RoundingMode.FLOOR);//不四舍五入
            String p = format.format(number / 10000.0);//format 返回的是字符串
            return p + "W";
        }
        return blueScore;
    }

    public static String chanceW2(String blueScore) {
        if (blueScore != null && !blueScore.isEmpty() && blueScore.length() >= 6) {
////                   财富值6位数用W显示

            String p = blueScore.substring(0, blueScore.length() - 4);
            return p + "W";
        }
        return blueScore;
    }

    public static StringBuffer lpNumber(String lpNumber) {

        if (lpNumber != null && !lpNumber.isEmpty() && lpNumber.length() > 2) {
            StringBuffer sb = new StringBuffer(lpNumber);
            sb.insert(2, ' ');
            return sb;
        } else {
            return null;
        }
    }


    //是否为空
    public static boolean isNull(String s) {
        return s == null || s.isEmpty();
    }


    //是否为空
    public static boolean isEtNull(EditText s) {
        return s == null || s.getText() == null || s.getText().toString().isEmpty() || "".equals(s.getText().toString());
    }


    /**
     * 获取当前app version code
     */
    public static long getAppVersionCode(Context context) {
        long appVersionCode = -1;
        try {
            PackageInfo packageInfo = context.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                appVersionCode = packageInfo.getLongVersionCode();
            } else {
                appVersionCode = packageInfo.versionCode;
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("", e.getMessage());
        }
        return appVersionCode;
    }

    /**
     * 获取当前app version name
     */
    public static String getAppVersionName(Context context) {
        String appVersionName = "";
        try {
            PackageInfo packageInfo = context.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            appVersionName = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("", e.getMessage());
        }
        return appVersionName;
    }

    /**
     * 银行卡拼接
     *
     * @param content
     * @return
     */
    public static String addSpeaceByCredit(String content) {
        if (TextUtils.isEmpty(content)) {
            return "";
        }
//去空格
        content = content.replaceAll(" ", "");
        if (TextUtils.isEmpty(content)) {
            return "";
        }

        StringBuilder newString = new StringBuilder();
        for (int i = 1; i <= content.length(); i++) {
//当为第4位时，并且不是最后一个第4位时
//拼接字符的同时，拼接一个空格
//如果在最后一个第四位也拼接，会产生空格无法删除的问题
//因为一删除，马上触发输入框改变监听，又重新生成了空格
            if (i % 4 == 0 && i != content.length()) {
                newString.append(content.charAt(i - 1) + " ");
            } else {
//如果不是4位的倍数，则直接拼接字符即可
                newString.append(content.charAt(i - 1));

            }
        }
        return newString.toString();
    }

    /**
     * 替换字符串某个位置的字段
     *
     * @param start         替换开始位置包含
     * @param end           替换结束位置包含
     * @param replaceString 替换字符串
     * @param oldString     原始字符串
     * @return
     */
    public static String replace(int start, int end, String replaceString, String oldString) {
        StringBuilder stringBuilder = new StringBuilder(oldString);
        stringBuilder.replace(start, end, replaceString);
        return stringBuilder.toString();
    }


    /**
     * 根据手机的分辨率从 dp 的单位 转成为 px(像素)
     */
    public static int dip2px(Context context, float dpValue) {
        if (context != null) {
            final float scale = context.getResources().getDisplayMetrics().density;
            return (int) (dpValue * scale + 0.5f);
        }
        return 0;
    }

    /**
     * 根据手机的分辨率从 px(像素) 的单位 转成为 dp
     */
    public static int px2dip(Context context, float pxValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (pxValue / scale + 0.5f);
    }

    /*弹出软键盘*/
    public static void showSoftInputFromWindow(EditText editText) {
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();
        InputMethodManager inputManager =
                (InputMethodManager) editText.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        inputManager.showSoftInput(editText, 0);
    }

    /**
     * 收起键盘
     *
     * @param view
     */
    public static void hintKeyBoards(View view) {
        InputMethodManager imm = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm.isActive()) //有显示键盘，隐藏
            imm.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);

    }


    /**
     * 获取assets文件
     *
     * @param context
     * @return
     */
    public static byte[] getAssetsStyle(Context context, String fileName) {
        byte[] buffer1 = null;
        InputStream is1 = null;
        try {
            is1 = context.getResources().getAssets().open(fileName);
            int lenght1 = is1.available();
            buffer1 = new byte[lenght1];
            is1.read(buffer1);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (is1 != null) {
                    is1.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return buffer1;
    }

    //地址是否合规
    public static boolean isURL(String str) {
        //转换为小写
        if (str != null && !str.isEmpty()) {
            str = str.toLowerCase();
            String regex = "(^[0-9a-zA-Z_!~*'().;?:@&=+$,%#-]+$)";
            return str.matches(regex);
        } else {
            return false;
        }
    }

    public static String getDiskCacheDir(Context mContext) {
        String cachePath;
        if (Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
            cachePath = mContext.getExternalCacheDir().getPath();
        } else {
            cachePath = mContext.getCacheDir().getPath();
        }
        return cachePath;
    }


    /**
     * 获取当前手机系统版本号
     *
     * @return 系统版本号
     */
    public static String getSystemVersion() {
        return Build.VERSION.RELEASE;
    }


    public static int getSDKVersionNumber() {
        return Build.VERSION.SDK_INT;
    }

    /**
     * 获取手机型号
     *
     * @return 手机型号
     */
    public static String getSystemModel() {
        return Build.MODEL;
    }

    /**
     * 获取手机厂商
     *
     * @return 手机厂商
     */
    public static String getDeviceBrand() {
        return Build.BRAND;
    }

    /**
     * 获取屏幕宽,高
     */
    public static Point getScreen(Context context) {
        if (context == null) {
            return null;
        }
        Display display;
        // 通过Activity类中的getWindowManager()方法获取窗口管理，再调用getDefaultDisplay()方法获取获取Display对象
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display = getDisplayApiR(context);
        } else {
            display = getDisplayApiL(context);
        }
        // 方法一(推荐使用)使用Point来保存屏幕宽、高两个数据
        Point outSize = new Point();
        // 通过Display对象获取屏幕宽、高数据并保存到Point对象中
        display.getSize(outSize);
        // 从Point对象中获取宽、高
//        int x = outSize.x;
//        int y = outSize.y;
        return outSize;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private static Display getDisplayApiL(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        return wm.getDefaultDisplay();
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    private static Display getDisplayApiR(Context context) {
        return context.getDisplay();
    }


    /**
     * 获取ip地址
     *
     * @param context
     * @return
     */
    public static String getIPAddress(Context context) {
        NetworkInfo info = ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        if (info != null && info.isConnected()) {
            if (info.getType() == ConnectivityManager.TYPE_MOBILE) {//当前使用2G/3G/4G网络
                try {
                    //Enumeration<NetworkInterface> en=NetworkInterface.getNetworkInterfaces();
                    for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements(); ) {
                        NetworkInterface intf = en.nextElement();
                        for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements(); ) {
                            InetAddress inetAddress = enumIpAddr.nextElement();
                            if (!inetAddress.isLoopbackAddress() && inetAddress instanceof Inet4Address) {
                                return inetAddress.getHostAddress();
                            }
                        }
                    }
                } catch (SocketException e) {
                    e.printStackTrace();
                }

            } else if (info.getType() == ConnectivityManager.TYPE_WIFI) {//当前使用无线网络
                WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                String ipAddress = intIP2StringIP(wifiInfo.getIpAddress());//得到IPV4地址
                return ipAddress;
            }
        } else {
            //当前无网络连接,请在设置中打开网络
        }
        return "127.0.0.1";
    }

    public static String intIP2StringIP(int ip) {
        return (ip & 0xFF) + "." +
                ((ip >> 8) & 0xFF) + "." +
                ((ip >> 16) & 0xFF) + "." +
                (ip >> 24 & 0xFF);
    }


    /**
     * Java截取字符串的指定字节数长度
     *
     * @param len
     * @return
     */

    public static String getStringLen(String source, int len) {
        if (source == null || source.length() == 0) {
            return source;
        }
        int count = 0;
        StringBuilder newString = new StringBuilder();
        for (int i = 0; i < source.length(); i++) {
            int codePoint = Character.codePointAt(source.toCharArray(), i);

            if (isChinese(source.charAt(i))) {
                //是中文算两个
                count += 2;
                if (count <= len) {
                    newString.append(source.charAt(i));
                } else {
                    return newString.append("...").toString();
                }
            } else if (isEmojiCharacter(codePoint) && i < source.length() - 1) {
                //是emoji算1个,一个emoji占两个char
                count++;
                if (count <= len) {
                    newString.append(source.charAt(i));
                    newString.append(source.charAt(i + 1));
                } else {
                    return newString.append("...").toString();
                }
                i++;
            } else {
                //英文和其他
                count++;
                if (count <= len) {
                    newString.append(source.charAt(i));
                } else {
                    return newString.append("...").toString();
                }
            }
        }
        return newString.toString();
    }

    /**
     * 是否是中文
     *
     * @param c
     * @return
     */
    private static boolean isChinese(char c) {
        Character.UnicodeBlock ub = Character.UnicodeBlock.of(c);
        if (ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || ub == Character.UnicodeBlock.GENERAL_PUNCTUATION
                || ub == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || ub == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS) {
            return true;
        }
        return false;
    }

    public static boolean isEmojiCharacter(int codePoint) {
        return (0x0080 <= codePoint && codePoint <= 0x02AF) ||
                (0x0300 <= codePoint && codePoint <= 0x03FF) ||
                (0x0600 <= codePoint && codePoint <= 0x06FF) ||
                (0x0C00 <= codePoint && codePoint <= 0x0C7F) ||
                (0x1DC0 <= codePoint && codePoint <= 0x1DFF) ||
                (0x1E00 <= codePoint && codePoint <= 0x1EFF) ||
                (0x2000 <= codePoint && codePoint <= 0x209F) ||
                (0x20D0 <= codePoint && codePoint <= 0x214F) ||
                (0x2190 <= codePoint && codePoint <= 0x23FF) ||
                (0x2460 <= codePoint && codePoint <= 0x25FF) ||
                (0x2600 <= codePoint && codePoint <= 0x27EF) ||
                (0x2900 <= codePoint && codePoint <= 0x29FF) ||
                (0x2B00 <= codePoint && codePoint <= 0x2BFF) ||
                (0x2C60 <= codePoint && codePoint <= 0x2C7F) ||
                (0x2E00 <= codePoint && codePoint <= 0x2E7F) ||
                (0xA490 <= codePoint && codePoint <= 0xA4CF) ||
                (0xE000 <= codePoint && codePoint <= 0xF8FF) ||
                (0xFE00 <= codePoint && codePoint <= 0xFE0F) ||
                (0xFE30 <= codePoint && codePoint <= 0xFE4F) ||
                (0x1F000 <= codePoint && codePoint <= 0x1F02F) ||
                (0x1F0A0 <= codePoint && codePoint <= 0x1F0FF) ||
                (0x1F100 <= codePoint && codePoint <= 0x1F64F) ||
                (0x1F680 <= codePoint && codePoint <= 0x1F6FF) ||
                (0x1F910 <= codePoint && codePoint <= 0x1F96B) ||
                (0x1F980 <= codePoint && codePoint <= 0x1F9E0);


    }


    /**
     * 检查权限是否申请
     *
     * @param context
     * @param permission
     * @return
     */
    public static Boolean isPermission(Context context, String permission) {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }


    public static String number2Hex(int value, int byteLength) {
        StringBuilder hex = new StringBuilder(Integer.toHexString(value).toUpperCase());
        if (byteLength <= 0) {
            byteLength = hex.length() / 2 + (hex.length() % 2);
        }
        byteLength = byteLength * 2;

        while (byteLength - hex.length() > 0) {
            hex.insert(0, "0");
        }
        return hex.toString();
    }

    /**
     * 加水印本地
     */
    public static File putFileWakerBd(Context context, String fileUrl, String lng, String lat, String address, String name, String ebh) {
        Bitmap bitmap = PictureCompressUtil.saveWaterMask(context, 3, PictureCompressUtil.getBitmap(fileUrl),
                lng, lat, address, name, ebh);
        File file = PictureCompressUtil.compressByQuality(bitmap, 50, 2000);
        // 创建 RequestBody，用于封装构建RequestBody
        // RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        if (file != null) {
//            RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpg"), file);
//            MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);
//            mainImp.putFile(this, sequent, body);
            return file;
        }
        return null;
    }
}
