package com.example.asynctaskloaderexample;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity
        implements LoaderManager.LoaderCallbacks<String> {

    private EditText mBookInput;
    private TextView mTitleText;
    private TextView mAuthorText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mBookInput = findViewById(R.id.bookInput);
        mTitleText = findViewById(R.id.titleText);
        mAuthorText = findViewById(R.id.authorText);

        if (LoaderManager.getInstance(this).getLoader(0) != null) {
            LoaderManager.getInstance(this).initLoader(0, null, this);
        }
    }

    @SuppressLint("SetTextI18n")
    public void searchBooks(View view) {
        String queryString = mBookInput.getText().toString();

        mTitleText.setText("Đang tìm kiếm dữ liệu...");
        mAuthorText.setText("");

        Bundle queryBundle = new Bundle();
        queryBundle.putString("queryString", queryString);

        // Kích hoạt khởi động lại tiến trình Loader (Tương ứng cấu trúc restartLoader ở slide 8)
        LoaderManager.getInstance(this).restartLoader(0, queryBundle, this);
    }


    @NonNull
    @Override
    public Loader<String> onCreateLoader(int id, @Nullable Bundle args) {
        String queryString = "";
        if (args != null) {
            queryString = args.getString("queryString");
        }
        // Trả về thực thể BookLoader mới để chạy ngầm
        return new BookLoader(this, queryString);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onLoadFinished(@NonNull Loader<String> loader, String data) {
        try {
            JSONObject jsonObject = new JSONObject(data);
            String title = jsonObject.getString("title");
            String author = jsonObject.getString("author");

            mTitleText.setText("Tên sách: " + title);
            mAuthorText.setText("Tác giả: " + author);
        } catch (Exception e) {
            mTitleText.setText("Không tìm thấy kết quả hợp lệ.");
            mAuthorText.setText("");
            e.printStackTrace();
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<String> loader) {
    }
}