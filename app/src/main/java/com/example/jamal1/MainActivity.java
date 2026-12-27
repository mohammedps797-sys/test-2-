package com.example.jamal1;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://www.googleapis.com/";
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";
    private static final int MAX_RESULTS = 20;

    private EditText etSearch;
    private Button btnSearch;
    private Spinner spinnerSort;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private RecyclerView recyclerView;

    private VideoAdapter adapter;
    private YouTubeApiService apiService;

    private final String[] sortLabels = {"Relevance", "Date (Newest)", "View Count", "Rating"};
    private final String[] sortValues = {"relevance", "date", "viewCount", "rating"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ربط العناصر
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        spinnerSort = findViewById(R.id.spinnerSort);
        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);
        recyclerView = findViewById(R.id.recyclerView);

        // إعداد RecyclerView
        adapter = new VideoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // إعداد Spinner الترتيب
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, sortLabels);
        spinnerSort.setAdapter(spinnerAdapter);

        // إعداد Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(YouTubeApiService.class);

        // البحث عند الضغط على زر Search
        btnSearch.setOnClickListener(v -> performSearch());

        // البحث عند الضغط على زر Enter في الكيبورد
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim();

        // 1. التحقق من أن حقل البحث غير فارغ
        if (query.isEmpty()) {
            etSearch.setError("Please enter a search query");
            showStatus("Please enter a search keyword to begin.");
            adapter.setVideos(null);
            return;
        }

        // 2. التحقق من وجود مفتاح API
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            showStatus("Error: API Key is missing.");
            return;
        }

        // إخفاء لوحة المفاتيح
        hideKeyboard();

        // إظهار مؤشر التحميل وإخفاء رسالة الخطأ
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        String selectedOrder = sortValues[spinnerSort.getSelectedItemPosition()];

        // إرسال الطلب في خيط خلفي (Retrofit ينفذه تلقائياً خارج Main Thread)
        Call<YouTubeResponse> call = apiService.searchVideos(
                "snippet",
                "video",
                query,
                MAX_RESULTS,
                selectedOrder,
                API_KEY
        );

        call.enqueue(new Callback<YouTubeResponse>() {
            @Override
            public void onResponse(@NonNull Call<YouTubeResponse> call, @NonNull Response<YouTubeResponse> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().items == null || response.body().items.isEmpty()) {
                        // لا توجد نتائج
                        adapter.setVideos(null);
                        showStatus("No videos found for \"" + query + "\".");
                    } else {
                        // عرض النتائج بنجاح
                        adapter.setVideos(response.body().items);
                        recyclerView.setVisibility(View.VISIBLE);
                        tvStatus.setVisibility(View.GONE);
                    }
                } else {
                    // معالجة أخطاء API مثل مفتاح خاطئ (400 / 403)
                    adapter.setVideos(null);
                    if (response.code() == 400 || response.code() == 403) {
                        showStatus("Invalid API Key or Quota Exceeded (Error " + response.code() + ").");
                    } else {
                        showStatus("Server error: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<YouTubeResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                adapter.setVideos(null);
                showStatus("Network failure. Please check your internet connection.");
            }
        });
    }

    private void showStatus(String message) {
        tvStatus.setText(message);
        tvStatus.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }
}