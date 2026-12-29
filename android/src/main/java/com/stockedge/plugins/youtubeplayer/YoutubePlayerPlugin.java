package com.stockedge.plugins.youtubeplayer;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "YoutubePlayer")
public class YoutubePlayerPlugin extends Plugin {

    private YoutubePlayer player;

    @PluginMethod
    public void play(PluginCall call) {
        String videoId = call.getString("videoId");
        if (videoId == null) {
            call.reject("videoId required");
            return;
        }

        getActivity().runOnUiThread(() -> {
            if (getActivity().isFinishing() || getActivity().isDestroyed()) {
                call.reject("Activity is not available");
                return;
            }

            if (player != null) {
                player.dismiss();
            }
            player = new YoutubePlayer(getActivity());
            player.play(videoId);

            JSObject ret = new JSObject();
            ret.put("status", "player opening");
            call.resolve(ret);
        });
    }

    @Override
    protected void handleOnPause() {
        if (player != null) {
            player.onPause();
        }
    }

    @Override
    protected void handleOnResume() {
        if (player != null) {
            player.onResume();
        }
    }

    @Override
    protected void handleOnDestroy() {
        if (player != null) {
            player.dismiss();
            player = null;
        }
    }
}
