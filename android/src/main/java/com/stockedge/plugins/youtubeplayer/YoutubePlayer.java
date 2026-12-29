package com.stockedge.plugins.youtubeplayer;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.getcapacitor.Logger;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

/** Plays a video with the YouTube IFrame API in a black dialog that the back action closes. */
public class YoutubePlayer {

    private final Activity activity;
    private Dialog dialog;
    private FrameLayout container;
    private WebView webView;
    private View fullscreenView;
    private WebChromeClient.CustomViewCallback fullscreenCallback;

    public YoutubePlayer(Activity activity) {
        this.activity = activity;
    }

    @SuppressLint("SetJavaScriptEnabled")
    public void play(String videoId) {
        container = new FrameLayout(activity);
        container.setBackgroundColor(Color.BLACK);
        ViewCompat.setOnApplyWindowInsetsListener(container, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        webView = new WebView(activity);
        webView.setBackgroundColor(Color.BLACK);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new PlayerWebViewClient());
        webView.setWebChromeClient(new PlayerChromeClient());
        container.addView(webView, matchParent());

        dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar) {
            // Back leaves fullscreen first, then closes the player.
            @Override
            public void cancel() {
                if (fullscreenView != null) {
                    exitFullscreen();
                } else {
                    super.cancel();
                }
            }
        };
        dialog.setContentView(container, matchParent());
        dialog.setOnDismissListener((d) -> release());
        dialog.show();

        // YouTube identifies the embedding app by its Referer, which WebView takes from the base URL.
        // Without it the player fails with error 153.
        String origin = originFor(activity.getPackageName());
        webView.loadDataWithBaseURL(origin, buildHtml(videoId, origin), "text/html", "utf-8", null);
    }

    public void onPause() {
        if (webView != null) {
            webView.onPause();
        }
    }

    public void onResume() {
        if (webView != null) {
            webView.onResume();
        }
    }

    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    static String originFor(String packageName) {
        return "https://" + packageName.toLowerCase(Locale.ROOT);
    }

    static String buildHtml(String videoId, String origin) {
        String params;
        try {
            JSONObject playerVars = new JSONObject()
                .put("autoplay", 1)
                .put("playsinline", 1)
                .put("controls", 1)
                .put("rel", 0)
                .put("origin", origin);
            params = new JSONObject()
                .put("width", "100%")
                .put("height", "100%")
                .put("videoId", videoId)
                .put("playerVars", playerVars)
                .toString()
                .replace("<", "\\u003c");
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }

        return (
            "<!DOCTYPE html><html><head>" +
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
            "<meta name=\"referrer\" content=\"strict-origin-when-cross-origin\">" +
            "<style>html,body{margin:0;height:100%;background:#000;overflow:hidden}iframe{display:block;border:0}</style>" +
            "</head><body><div id=\"player\"></div><script>" +
            "function onYouTubeIframeAPIReady(){var params=" +
            params +
            ";params.events={onReady:function(e){e.target.playVideo();}};" +
            "new YT.Player('player',params);}" +
            "</script><script src=\"https://www.youtube.com/iframe_api\"></script></body></html>"
        );
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private void exitFullscreen() {
        if (fullscreenView == null) {
            return;
        }
        container.removeView(fullscreenView);
        fullscreenView = null;
        webView.setVisibility(View.VISIBLE);
        WebChromeClient.CustomViewCallback callback = fullscreenCallback;
        fullscreenCallback = null;
        callback.onCustomViewHidden();
    }

    private void release() {
        if (webView == null) {
            return;
        }
        exitFullscreen();
        container.removeView(webView);
        webView.destroy();
        webView = null;
        dialog = null;
    }

    private class PlayerWebViewClient extends WebViewClient {

        // Links such as "Watch on YouTube" open outside the player.
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (!request.isForMainFrame()) {
                return false;
            }
            String scheme = request.getUrl().getScheme();
            if ("https".equals(scheme) || "http".equals(scheme)) {
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
                } catch (ActivityNotFoundException e) {
                    Logger.warn("YoutubePlayer", "No app can open the link");
                }
            }
            return true;
        }

        // Close only the player when its renderer dies; by default the whole app would crash.
        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            dismiss();
            return true;
        }
    }

    private class PlayerChromeClient extends WebChromeClient {

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (fullscreenView != null) {
                callback.onCustomViewHidden();
                return;
            }
            fullscreenView = view;
            fullscreenCallback = callback;
            webView.setVisibility(View.INVISIBLE);
            container.addView(view, matchParent());
        }

        @Override
        public void onHideCustomView() {
            exitFullscreen();
        }
    }
}
