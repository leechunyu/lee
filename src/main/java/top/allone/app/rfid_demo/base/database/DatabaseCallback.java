package top.allone.app.demo.base.database;

public interface DatabaseCallback<T> {
    void onSuccess(T result);

    void onError(Exception e);
}
