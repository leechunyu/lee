package top.allone.app.rfid_demo.manager;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import top.allone.app.rfid_demo.base.database.AppDatabase;
import top.allone.app.rfid_demo.dao.UserDao;
import top.allone.app.rfid_demo.dao.entity.UserEntity;

/**
 * UserEntity管理类
 * 提供用户实体的增删改查等操作的封装
 */
public class UserEntityManager {
    private static UserEntityManager instance;
    private AppDatabase database;
    private UserDao userDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    private UserEntityManager(Context context) {
        database = AppDatabase.getDatabase(context.getApplicationContext());
        userDao = database.userDao();
        executorService = Executors.newFixedThreadPool(3);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized UserEntityManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserEntityManager(context);
        }
        return instance;
    }

    /**
     * 异步插入用户
     *
     * @param user     用户实体
     * @param callback 回调接口
     */
    public void insertUser(UserEntity user, UserOperationCallback<Long> callback) {
        executorService.execute(() -> {
            try {
                long userId = userDao.insert(user);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(userId);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步插入用户
     *
     * @param user 用户实体
     * @return 用户ID
     * @throws Exception 插入异常
     */
    public long insertUserSync(UserEntity user) throws Exception {
        return userDao.insert(user);
    }

    /**
     * 异步批量插入用户
     *
     * @param users    用户列表
     * @param callback 回调接口
     */
    public void insertUsers(List<UserEntity> users, UserOperationCallback<long[]> callback) {
        executorService.execute(() -> {
            try {
                long[] userIds = userDao.insert(users);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(userIds);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步批量插入用户
     *
     * @param users 用户列表
     * @return 用户ID数组
     * @throws Exception 插入异常
     */
    public long[] insertUsersSync(List<UserEntity> users) throws Exception {
        return userDao.insert(users);
    }

    /**
     * 异步更新用户
     *
     * @param user     用户实体
     * @param callback 回调接口
     */
    public void updateUser(UserEntity user, UserOperationCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int rowsAffected = userDao.update(user);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(rowsAffected);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步更新用户
     *
     * @param user 用户实体
     * @return 影响的行数
     * @throws Exception 更新异常
     */
    public int updateUserSync(UserEntity user) throws Exception {
        return userDao.update(user);
    }

    /**
     * 异步删除用户
     *
     * @param user     用户实体
     * @param callback 回调接口
     */
    public void deleteUser(UserEntity user, UserOperationCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int rowsAffected = userDao.delete(user);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(rowsAffected);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步删除用户
     *
     * @param user 用户实体
     * @return 影响的行数
     * @throws Exception 删除异常
     */
    public int deleteUserSync(UserEntity user) throws Exception {
        return userDao.delete(user);
    }

    /**
     * 异步插入或更新用户
     *
     * @param user     用户实体
     * @param callback 回调接口
     */
    public void insertOrUpdateUser(UserEntity user, UserOperationCallback<Long> callback) {
        executorService.execute(() -> {
            try {
                long userId = userDao.insertOrUpdate(user);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(userId);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步插入或更新用户
     *
     * @param user 用户实体
     * @return 用户ID
     */
    public long insertOrUpdateUserSync(UserEntity user) {
        return userDao.insertOrUpdate(user);
    }

    /**
     * 异步获取所有用户
     *
     * @param callback 回调接口
     */
    public void getAllUsers(UserListCallback callback) {
        executorService.execute(() -> {
            try {
                List<UserEntity> users = userDao.getAllUsers();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(users);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步获取所有用户
     *
     * @return 用户列表
     * @throws Exception 查询异常
     */
    public List<UserEntity> getAllUsersSync() throws Exception {
        return userDao.getAllUsers();
    }

    /**
     * 异步根据ID获取用户
     *
     * @param userId   用户ID
     * @param callback 回调接口
     */
    public void getUserById(int userId, UserCallback callback) {
        executorService.execute(() -> {
            try {
                UserEntity user = userDao.getUserById(userId);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步根据ID获取用户
     *
     * @param userId 用户ID
     * @return 用户实体
     * @throws Exception 查询异常
     */
    public UserEntity getUserByIdSync(int userId) throws Exception {
        return userDao.getUserById(userId);
    }

    /**
     * 异步根据邮箱获取用户
     *
     * @param email    用户邮箱
     * @param callback 回调接口
     */
    public void getUserByEmail(String email, UserCallback callback) {
        executorService.execute(() -> {
            try {
                UserEntity user = userDao.getUserByEmail(email);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 异步根据邮箱获取用户
     *
     * @param qrcode   用户邮箱
     * @param callback 回调接口
     */
    public void getUserByQrcode(String qrcode, UserCallback callback) {
        executorService.execute(() -> {
            try {
                UserEntity user = userDao.getUserByQrcode(qrcode);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    public void getUserByEpc(String epcHex, UserCallback callback) {
        executorService.execute(() -> {
            try {
                UserEntity user = userDao.getUserByEpc(epcHex);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步根据邮箱获取用户
     *
     * @param email 用户邮箱
     * @return 用户实体
     * @throws Exception 查询异常
     */
    public UserEntity getUserByEmailSync(String email) throws Exception {
        return userDao.getUserByEmail(email);
    }

    /**
     * 异步删除所有用户
     *
     * @param callback 回调接口
     */
    public void deleteAllUsers(UserOperationCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int rowsAffected = userDao.deleteAllUsers();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(rowsAffected);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步删除所有用户
     *
     * @return 影响的行数
     * @throws Exception 删除异常
     */
    public int deleteAllUsersSync() throws Exception {
        return userDao.deleteAllUsers();
    }

    /**
     * 异步获取用户数量
     *
     * @param callback 回调接口
     */
    public void getUserCount(UserOperationCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int count = userDao.getUserCount();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(count);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步获取用户数量
     *
     * @return 用户数量
     * @throws Exception 查询异常
     */
    public int getUserCountSync() throws Exception {
        return userDao.getUserCount();
    }

    /**
     * 异步分页获取用户
     *
     * @param limit    每页数量
     * @param offset   偏移量
     * @param callback 回调接口
     */
    public void getUsersWithPagination(int limit, int offset, UserListCallback callback) {
        executorService.execute(() -> {
            try {
                List<UserEntity> users = userDao.getUsersWithPagination(limit, offset);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(users);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 同步分页获取用户
     *
     * @param limit  每页数量
     * @param offset 偏移量
     * @return 用户列表
     * @throws Exception 查询异常
     *                   第一个参数 limit：每页显示的用户数量
     *                   第二个参数 offset：偏移量，通常为 页码 × 每页数量
     */
    public List<UserEntity> getUsersWithPaginationSync(int limit, int offset) throws Exception {
        return userDao.getUsersWithPagination(limit, offset);
    }

    /**
     * 同步根据状态获取用户
     *
     * @param status 状态值
     * @return 用户列表
     */
    public List<UserEntity> getAllUsersByStatus(String status) {
        try {
            return userDao.getAllUsersByStatus(status);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 异步根据状态获取用户
     *
     * @param status   状态值
     * @param callback 回调接口
     */
    public void getAllUsersByStatus(String status, UserListCallback callback) {
        executorService.execute(() -> {
            try {
                List<UserEntity> users = userDao.getAllUsersByStatus(status);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSuccess(users);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
            }
        });
    }

    /**
     * 关闭资源
     */
    public void close() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
        instance = null;
    }

    // 回调接口定义
    public interface UserCallback {
        void onSuccess(UserEntity user);

        void onError(Exception e);
    }

    public interface UserListCallback {
        void onSuccess(List<UserEntity> users);

        void onError(Exception e);
    }

    public interface UserOperationCallback<T> {
        void onSuccess(T result);

        void onError(Exception e);
    }
}