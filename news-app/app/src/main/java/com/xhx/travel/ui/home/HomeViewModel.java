package com.xhx.travel.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.xhx.travel.bean.BaseResp;
import com.xhx.travel.bean.News;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import kotlinx.coroutines.GlobalScope;

public class HomeViewModel extends ViewModel {
    private MutableLiveData<List<News>> mData = new MutableLiveData<>();
    public MutableLiveData<News> mNews = new MutableLiveData<>();
    public Map<String, News> cacheMap = new HashMap<>();
    public Map<String, News> collectMap = new HashMap<>();


    public HomeViewModel() {
    }


    public void refreshData(int page, String category, String words) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpRequest get = HttpUtil.createGet("https://api2.newsminer.net/svc/news/queryNewsList?startDate=2020-06-20&endDate=2024-08-30&size=15&words=" + words + "&categories=" + category + "&page=" + page);
                HttpResponse execute = get.execute();
                if (execute.isOk()) {
                    String body = execute.body();
                    Type type = new TypeToken<BaseResp<List<News>>>() {
                    }.getType();
                    BaseResp<List<News>> baseResp = new Gson().fromJson(body, type);
                    List<News> data = baseResp.getData();
                    mData.postValue(data);
                }

            }
        }).start();
    }


    public LiveData<List<News>> getData() {
        return mData;
    }
}