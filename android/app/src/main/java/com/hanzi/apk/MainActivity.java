package com.hanzi.apk;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.huawei.hms.ads.AdParam;
import com.huawei.hms.ads.HwAds;
import com.huawei.hms.ads.banner.BannerView;

/**
 * APK-версия тренажёра каллиграфии Hanzi.
 * WebView загружает веб-приложение из assets (без озвучки),
 * внизу отображается тестовая Banner-реклама HUAWEI (тестовый ID).
 */
public class MainActivity extends android.app.Activity {

    /**
     * Тестовый ID рекламного места Banner (HUAWEI Ads).
     * Для релиза заменить на 正式广告位 ID, полученный в Petal Ads.
     */
    private static final String TEST_BANNER_AD_ID = "testw6vs28auh3";

    private WebView webView;
    private BannerView bannerView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        // ---------- WebView ----------
        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        root.addView(webView);

        // ---------- Реклама HUAWEI (Banner, мелкий блок внизу) ----------
        HwAds.init(this);
        FrameLayout adContainer = new FrameLayout(this);
        adContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        bannerView = new BannerView(this);
        bannerView.setAdId(TEST_BANNER_AD_ID);
        bannerView.setBannerAdSize(com.huawei.hms.ads.BannerAdSize.BANNER_SIZE_360_57);
        bannerView.setBannerRefresh(30);
        adContainer.addView(bannerView);
        root.addView(adContainer);

        setContentView(root);

        // Загружаем локальную версию приложения из assets
        webView.loadUrl("file:///android_asset/index.html");

        // Загружаем тестовую Banner-рекламу
        bannerView.loadAd(new AdParam.Builder().build());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView != null) {
            webView.destroy();
        }
    }
}
