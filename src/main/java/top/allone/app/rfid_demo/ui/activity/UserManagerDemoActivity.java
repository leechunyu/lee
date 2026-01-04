package top.allone.app.rfid_demo.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import top.allone.app.rfid_demo.R;
import top.allone.app.rfid_demo.dao.entity.UserEntity;
import top.allone.app.rfid_demo.manager.UserEntityManager;

/**
 * UserEntityManager演示Activity
 */
public class UserManagerDemoActivity extends AppCompatActivity {
    private static final String TAG = "UserManagerrfid_demo";

    private UserEntityManager userEntityManager;
    private TextView resultTextView;
    private Button insertButton;
    private Button queryButton;
    private Button updateButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_manager_demo);

        initViews();
        initManager();
        setupClickListeners();
    }

    private void initViews() {
        resultTextView = findViewById(R.id.result_text);
        insertButton = findViewById(R.id.insert_button);
        queryButton = findViewById(R.id.query_button);
        updateButton = findViewById(R.id.update_button);
        deleteButton = findViewById(R.id.delete_button);
    }

    private void initManager() {
        userEntityManager = UserEntityManager.getInstance(this);
    }

    private void setupClickListeners() {
        insertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertUser();
            }
        });

        queryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                queryUsers();
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUser();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteUser();
            }
        });
    }

    private void insertUser() {
        // 创建用户实体
        UserEntity user = new UserEntity("测试用户", "test@example.com");
        user.setPhone("13800138000");
        user.setStatus("in");
        user.setQrCode("djjkljklgl");
        user.setUpdatedAt("2023-07-01 12:00:00");
        user.setAvatar("https://example.com/avatar.jpg");

        // 异步插入用户
        userEntityManager.insertUser(user, new UserEntityManager.UserOperationCallback<Long>() {
            @Override
            public void onSuccess(Long userId) {
                Log.d(TAG, "用户插入成功，用户ID: " + userId);
                runOnUiThread(() -> resultTextView.setText("用户插入成功，用户ID: " + userId));
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "用户插入失败", e);
                runOnUiThread(() -> resultTextView.setText("用户插入失败: " + e.getMessage()));
            }
        });
    }

    private void queryUsers() {
        // 异步获取所有用户
        userEntityManager.getAllUsers(new UserEntityManager.UserListCallback() {
            @Override
            public void onSuccess(List<UserEntity> users) {
                Log.d(TAG, "获取到 " + users.size() + " 个用户");
                StringBuilder sb = new StringBuilder();
                sb.append("获取到 ").append(users.size()).append(" 个用户:\n");
                for (int i = 0; i < users.size(); i++) {
                    UserEntity user = users.get(i);
                    sb.append(i + 1).append(". ")
                            .append("ID: ").append(user.id)
                            .append(", 姓名: ").append(user.name)
                            .append(", 邮箱: ").append(user.email)
                            .append(", 电话: ").append(user.phone)
                            .append(", 状态: ").append(user.status)
                            .append(", qrcode: ").append(user.qrCode)
                            .append("\n");
                }
                runOnUiThread(() -> resultTextView.setText(sb.toString()));
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "获取用户列表失败", e);
                runOnUiThread(() -> resultTextView.setText("获取用户列表失败: " + e.getMessage()));
            }
        });
    }

    private void updateUser() {
        // 获取第一个用户并更新
        userEntityManager.getAllUsers(new UserEntityManager.UserListCallback() {
            @Override
            public void onSuccess(List<UserEntity> users) {
                if (!users.isEmpty()) {
                    UserEntity user = users.get(0);
                    user.setPhone("13900139000");

                    userEntityManager.updateUser(user, new UserEntityManager.UserOperationCallback<Integer>() {
                        @Override
                        public void onSuccess(Integer result) {
                            Log.d(TAG, "用户更新成功，影响行数: " + result);
                            runOnUiThread(() -> resultTextView.setText("用户更新成功，影响行数: " + result));
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.e(TAG, "用户更新失败", e);
                            runOnUiThread(() -> resultTextView.setText("用户更新失败: " + e.getMessage()));
                        }
                    });
                } else {
                    runOnUiThread(() -> resultTextView.setText("没有用户可更新"));
                }
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "获取用户列表失败", e);
                runOnUiThread(() -> resultTextView.setText("获取用户列表失败: " + e.getMessage()));
            }
        });
    }

    private void deleteUser() {
        // 删除第一个用户
        userEntityManager.getAllUsers(new UserEntityManager.UserListCallback() {
            @Override
            public void onSuccess(List<UserEntity> users) {
                if (!users.isEmpty()) {
                    UserEntity user = users.get(0);

                    userEntityManager.deleteUser(user, new UserEntityManager.UserOperationCallback<Integer>() {
                        @Override
                        public void onSuccess(Integer result) {
                            Log.d(TAG, "用户删除成功，影响行数: " + result);
                            runOnUiThread(() -> resultTextView.setText("用户删除成功，影响行数: " + result));
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.e(TAG, "用户删除失败", e);
                            runOnUiThread(() -> resultTextView.setText("用户删除失败: " + e.getMessage()));
                        }
                    });
                } else {
                    runOnUiThread(() -> resultTextView.setText("没有用户可删除"));
                }
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "获取用户列表失败", e);
                runOnUiThread(() -> resultTextView.setText("获取用户列表失败: " + e.getMessage()));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 关闭资源
        if (userEntityManager != null) {
            userEntityManager.close();
        }
    }
}