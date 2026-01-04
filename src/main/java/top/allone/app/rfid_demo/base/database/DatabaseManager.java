package top.allone.app.demo.base.database;

import android.content.Context;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import top.allone.app.rfid_demo.base.database.AppDatabase;
import top.allone.app.rfid_demo.dao.entity.UserEntity;


public class DatabaseManager {
    private static volatile DatabaseManager INSTANCE;
    private final AppDatabase database;
    private final ExecutorService executorService;

    private DatabaseManager(@NonNull Context context) {
        database = AppDatabase.getDatabase(context);
        executorService = Executors.newFixedThreadPool(4);
    }

    public static DatabaseManager getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DatabaseManager(context);
                }
            }
        }
        return INSTANCE;
    }

    // User相关操作
    public void insertUser(UserEntity user, top.allone.app.demo.base.database.DatabaseCallback<Long> callback) {
        executorService.execute(() -> {
            try {
                long id = database.userDao().insert(user);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertOrUpdateUser(UserEntity user, top.allone.app.demo.base.database.DatabaseCallback<Long> callback) {
        executorService.execute(() -> {
            try {
                long id = database.userDao().insertOrUpdate(user);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getAllUsers(top.allone.app.demo.base.database.DatabaseCallback<List<UserEntity>> callback) {
        executorService.execute(() -> {
            try {
                List<UserEntity> users = database.userDao().getAllUsers();
                if (callback != null) {
                    callback.onSuccess(users);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getUserById(int id, top.allone.app.demo.base.database.DatabaseCallback<UserEntity> callback) {
        executorService.execute(() -> {
            try {
                UserEntity user = database.userDao().getUserById(id);
                if (callback != null) {
                    callback.onSuccess(user);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void updateUser(UserEntity user, top.allone.app.demo.base.database.DatabaseCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                user.updateTimestamp();
                int result = database.userDao().update(user);
                if (callback != null) {
                    callback.onSuccess(result);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void deleteUser(UserEntity user, top.allone.app.demo.base.database.DatabaseCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int result = database.userDao().delete(user);
                if (callback != null) {
                    callback.onSuccess(result);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void deleteAllUsers(top.allone.app.demo.base.database.DatabaseCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int result = database.userDao().deleteAllUsers();
                if (callback != null) {
                    callback.onSuccess(result);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getUserCount(top.allone.app.demo.base.database.DatabaseCallback<Integer> callback) {
        executorService.execute(() -> {
            try {
                int count = database.userDao().getUserCount();
                if (callback != null) {
                    callback.onSuccess(count);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    // 关闭数据库
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
        INSTANCE = null;
    }
}



