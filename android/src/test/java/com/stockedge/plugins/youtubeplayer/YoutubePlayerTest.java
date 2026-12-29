package com.stockedge.plugins.youtubeplayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoutubePlayerTest {

    @Test
    public void originIsHttpsAppId() {
        assertEquals("https://com.example.app", YoutubePlayer.originFor("com.example.App"));
    }

    @Test
    public void htmlContainsVideoId() {
        assertTrue(YoutubePlayer.buildHtml("dQw4w9WgXcQ", "https://com.example.app").contains("\"videoId\":\"dQw4w9WgXcQ\""));
    }

    @Test
    public void videoIdCannotBreakOutOfScript() {
        assertFalse(YoutubePlayer.buildHtml("</script><b>\"", "https://com.example.app").contains("</script><b>"));
    }
}
