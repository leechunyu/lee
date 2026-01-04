package top.allone.app.rfid_demo.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

import top.allone.app.rfid_demo.dao.entity.UserEntity;


@Dao
public interface UserDao {
    @Query("SELECT * FROM users")
    List<UserEntity> getAllUsers();

    @Query("SELECT * FROM users WHERE id = :id")
    UserEntity getUserById(int id);

    @Query("SELECT * FROM users WHERE id = :id")
    UserEntity getById(int id);

    @Query("SELECT * FROM users WHERE email = :email")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE qrcode = :qrcode")
    UserEntity getUserByQrcode(String qrcode);

    @Query("SELECT * FROM users WHERE epchex = :epchex")
    UserEntity getUserByEpc(String epchex);


    @Query("SELECT * FROM users")
    List<UserEntity> getAll();

    @Query("SELECT * FROM users LIMIT :limit OFFSET :offset")
    List<UserEntity> getUsersWithPagination(int limit, int offset);

    @Query("DELETE FROM users")
    int deleteAllUsers();

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();

    @Query("SELECT * FROM users WHERE status = :status")
    List<UserEntity> getAllUsersByStatus(String status);

    @Update
    int update(UserEntity user);

    @Delete
    int delete(UserEntity user);

    @Transaction
    default long insertOrUpdate(UserEntity user) {
        UserEntity existingUser = getUserByEmail(user.email);
        if (existingUser != null) {
            user.id = existingUser.id;
            user.updateTimestamp();
            update(user);
            return user.id;
        } else {
            return insert(user);
        }
    }

    @Insert
    long insert(UserEntity user);

    @Insert
    long[] insert(List<UserEntity> users);


}
