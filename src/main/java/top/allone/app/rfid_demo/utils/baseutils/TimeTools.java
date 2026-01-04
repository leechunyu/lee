package top.allone.app.rfid_demo.utils.baseutils;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TimeTools {

    /*
     * 将时间转换为时间戳
     * yyyy/MM/dd HH:mm:ss
     */
    public static long timeToStamp(String timers) {
        Date d = new Date();
        long timeStemp = 0;
        try {
            SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            d = sf.parse(timers);// 日期转换为时间戳
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        timeStemp = d.getTime();
        return timeStemp;
    }

    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  yyyy-MM-dd
     */
    public static String formateTrackTime(long trackTime) {
        String result = new SimpleDateFormat("yyyy-MM-dd").format(trackTime);
        return result;
    }

    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  yyyy/MM/dd
     */
    public static String formateTrackTime2(long trackTime) {
        String result = new SimpleDateFormat("yyyy/MM/dd").format(trackTime);
        return result;
    }

    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  1546071846000
     *                  yyyy年MM月dd日
     */
    public static String formateTrackTimeYear(long trackTime) {
        String result = new SimpleDateFormat("yyyy/MM/dd").format(trackTime);
        return result;
    }


    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  1546071846000
     *                  dd日
     */
    public static String formateTrackTimeDate(long trackTime) {
        String result = new SimpleDateFormat("dd日").format(trackTime);
        return result;
    }

    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  1546071846000
     *                  dd日 HH:mm:ss
     */
    public static String formateTrackTimeSs(long trackTime) {
        String result = new SimpleDateFormat("dd日 HH:mm:ss").format(trackTime);
        return result;
    }

    /**
     * 13位的豪秒级别的时间戳
     *
     * @param trackTime =  1546071846000
     * @param formart   = yyyy年MM月dd日 HH:mm:ss
     */
    public static String formateTrackTime(long trackTime, String formart) {
        String result = new SimpleDateFormat(formart).format(trackTime);
        return result;
    }


    /**
     * 获取当前时间 HH:mm:ss
     *
     * @return
     */
    public static String getGiftTime() {
        long timeStamp = System.currentTimeMillis();
        String result = new SimpleDateFormat("HH:mm:ss").format(timeStamp);
        return result;
    }

    /**
     * 获取当前时间 yyyy-MM
     *
     * @return
     */
    public static String getLiushuiTime() {
        long timeStamp = System.currentTimeMillis();
        String result = new SimpleDateFormat("yyyy-MM").format(timeStamp);
        return result;
    }

    /**
     * 分钟转天 时 分
     *
     * @param trackTime 分钟数
     * @return
     */
    public static String forMinTime(int trackTime) {

        int day = trackTime / (24 * 60);
        int hour = trackTime / 60 - day * 24;
        int min = trackTime - day * 24 * 60 - hour * 60;

        return day + "天" + hour + "小时" + min + "分";
    }

    /**
     * 秒转分 秒
     *
     * @param trackTime 秒
     * @return
     */
    public static String forSsTime(long trackTime) {

//        int day = trackTime / (24 * 60);
//        int hour = trackTime / 60 - day * 24;
        long min = trackTime / 60;
        long second = trackTime - min * 60;

        if (min < 10) {
            if (second < 10) {
                return "0" + min + ":" + "0" + second;
            } else {
                return "0" + min + ":" + second;
            }
        } else {
            if (second < 10) {
                return min + ":" + "0" + second;
            } else {
                return min + ":" + second;
            }
        }
    }

    public static String forSsTimeDay(long trackTime) {

        int ss = 1000;
        int mi = ss * 60;
        int hh = mi * 60;
        int dd = hh * 24;
        long day = trackTime / dd;
        long hour = (trackTime - day * dd) / hh;
        long minute = (trackTime - day * dd - hour * hh) / mi;
        long second = (trackTime - day * dd - hour * hh - minute * mi) / ss;

//        String strDay = day < 10 ? "0" + day : "" + day; //天
        String strDay = day + ""; //天
        String strHour = hour < 10 ? "0" + hour : "" + hour;//小时
        String strMinute = minute < 10 ? "0" + minute : "" + minute;//分钟
        String strSecond = second < 10 ? "0" + second : "" + second;//秒

        if (day < 0) {
            strDay = "0";
        }

        if (hour < 0) {
            strHour = "00";
        }

        if (minute < 0) {
            strMinute = "00";
        }

        if (second < 0) {
            strSecond = "00";
        }
        return strDay + "天" + strHour + ":" + strMinute + ":" + strSecond;
    }


    /**
     * 、时间戳转天 时 分 秒
     *
     * @param ms 时间戳
     * @return
     */
    public static String secondToHMTime(long ms) {
        int ss = 1000;
        int mi = ss * 60;
        int hh = mi * 60;
        int dd = hh * 24;
        long day = ms / dd;
        long hour = (ms - day * dd) / hh;
        long minute = (ms - day * dd - hour * hh) / mi;
        long second = (ms - day * dd - hour * hh - minute * mi) / ss;

        String strDay = day < 10 ? "0" + day : "" + day; //天
        String strHour = hour < 10 ? "0" + hour : "" + hour;//小时
        String strMinute = minute < 10 ? "0" + minute : "" + minute;//分钟
        String strSecond = second < 10 ? "0" + second : "" + second;//秒
        System.out.println(strDay);

        if (day < 0) {
            strDay = "00";
        }

        if (hour < 0) {
            strHour = "00";
        }

        if (minute < 0) {
            strMinute = "00";
        }

        if (second < 0) {
            strSecond = "00";
        }
        return strDay + "天：" + strHour + "时：" + strMinute + "分：" + strSecond + "秒";
    }


    /**
     * 时间戳返回文字描述的日期
     *
     * @param times
     * @return
     */
    public static String getTimeFormatText(long times) {
        long minute = 60 * 1000;// 1分钟
        long hour = 60 * minute;// 1小时
        long day = 24 * hour;// 1天
        long month = 31 * day;// 月
        long year = 12 * month;// 年

        Date date = new Date(times);
        if (date == null) {
            return null;
        }


        long diff = new Date().getTime() - date.getTime();
        long r = 0;

        if (date.getYear() != new Date().getYear()) {
            return formateTrackTime(date.getTime(), "yyyy-MM-dd");
        }

        if (diff > day) {
            return formateTrackTime(date.getTime(), "MM-dd");
        }


        if (diff > hour) {
            if (date.getDay() != new Date().getDay()) {
                return formateTrackTime(date.getTime(), "昨天 HH:mm");
            } else {
                return (diff / hour) + "小时前";
//                return formateTrackTime(date.getTime(), "HH：mm");
            }
        }

        if (diff > minute) {
            r = (diff / minute);
            return r + "分钟前";
        }
        return "刚刚";
    }

    /**
     * 时间戳返回文字描述的日期
     *
     * @param time
     * @return
     */
    public static String getTimeFormatText(String time) {
        long times = timeToStamp(time);
        long minute = 60 * 1000;// 1分钟
        long hour = 60 * minute;// 1小时
        long day = 24 * hour;// 1天
        long month = 31 * day;// 月
        long year = 12 * month;// 年

        Date date = new Date(times);
        if (date == null) {
            return null;
        }

        long diff = new Date().getTime() - date.getTime();
        long r = 0;

        if (date.getYear() != new Date().getYear()) {
            return formateTrackTime(date.getTime(), "yyyy-MM-dd");
        }

        if (diff > day) {
            return formateTrackTime(date.getTime(), "MM-dd");
        }


        if (diff > hour) {
            if (date.getDay() != new Date().getDay()) {
                return formateTrackTime(date.getTime(), "昨天 HH:mm");
            } else {
                return (diff / hour) + "小时前";
//                return formateTrackTime(date.getTime(), "HH：mm");
            }
        }

        if (diff > minute) {
            r = (diff / minute);
            return r + "分钟前";
        }
        return "刚刚";
    }

    /**
     * 时间戳返回我的道具描述的日期
     *
     * @param time
     * @return
     */
    public static String getDaojuTimeFormatText(String time) {
        long times = timeToStamp(time);
        long minute = 60 * 1000;// 1分钟
        long hour = 60 * minute;// 1小时
        long day = 24 * hour;// 1天
        long month = 31 * day;// 月
        long year = 12 * month;// 年

        Date date = new Date(times);
        if (date == null) {
            return null;
        }


        long diff = date.getTime() - new Date().getTime();
        long r = 0;

//        if (diff < 0) {
//            return "已过期";
//        }

        if (diff < -day) {
            return "已过期";
        }

        if (diff > day) {
            return (diff / day) + 1 + "天内到期";
        } else {
            if (diff < 0) {
                return "2天内到期";

            } else {
                return "1天内到期";
            }
        }


    }

    /**
     * 获取距离下一个小时的时间戳差值
     *
     * @return
     */
    public static long getNextHour() {
        Calendar c = Calendar.getInstance();
//加一个小时,设置对应的分和秒为0则得到了下一个整点的时间.
        c.add(Calendar.HOUR_OF_DAY, 1);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        long ss = c.getTime().getTime() - System.currentTimeMillis();
        return ss;
    }

    /**
     * 获取当前时间 HH:mm:ss
     *
     * @return
     */
    public static String getNowTime() {
        long timeStamp = System.currentTimeMillis();
        String result = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(timeStamp);
        return result;
    }

    public static String getNowTime(String pattern) {
        long timeStamp = System.currentTimeMillis();
        String result = new SimpleDateFormat(pattern).format(timeStamp);
        return result;
    }

}
