package com.example.bmiassignment02;
import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.List;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

/** 使用练习 App 的独立数据库和假网络连接，不发送真实 API 请求。 */
@RunWith(AndroidJUnit4.class)
public class PracticeStorageAndNetworkTest {
    @Test public void sqliteReplacesDailyRecordAndOrdersDates() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.electricitypractice",c.getPackageName());
        ElectricityHistoryRepository repo=ElectricityHistoryRepository.get(c);
        String where="day LIKE ?";String[] args={"2098-08-%"};
        repo.getWritableDatabase().delete("daily_bill",where,args);
        try {
            repo.save("2098-08-21",ElectricityCalculator.calculate("450","RESIDENT"));
            repo.save("2098-08-01",ElectricityCalculator.calculate("0","RESIDENT"));
            repo.save("2098-08-11",ElectricityCalculator.calculate("450","RESIDENT"));
            repo.save("2098-08-06",ElectricityCalculator.calculate("0","RESIDENT"));
            repo.save("2098-08-06",ElectricityCalculator.calculate("450","BUSINESS"));
            List<ElectricityHistoryRepository.Entry> rows=repo.month("2098-08");
            assertEquals(4,rows.size());assertEquals("2098-08-01",rows.get(0).day);
            assertEquals(0,rows.get(0).bill,0);
            assertEquals("2098-08-06",rows.get(1).day);assertEquals(540,rows.get(1).bill,0);
            assertEquals("2098-08-21",rows.get(3).day);assertEquals(310,rows.get(3).bill,0);
            assertTrue(repo.month("2098-08' OR 1=1 --").isEmpty());
        } finally {repo.getWritableDatabase().delete("daily_bill",where,args);}
    }
    @Test public void selectedLanguageAndExactSummaryAreSent() throws Exception {
        String summary="Usage: 450 kWh; Tariff: RESIDENT; Bill: 310";
        JSONObject en=DeepSeekClient.buildRequest(summary,false),zh=DeepSeekClient.buildRequest(summary,true);
        assertTrue(en.getJSONArray("messages").getJSONObject(0).getString("content").contains("English"));
        assertTrue(zh.getJSONArray("messages").getJSONObject(0).getString("content").contains("简体中文"));
        assertEquals(summary,en.getJSONArray("messages").getJSONObject(1).getString("content"));
        assertFalse(en.toString().contains("parking"));
    }
    @Test public void fakeHttpSuccessAndFailureAreHandled() throws Exception {
        FakeConnection good=new FakeConnection(200,"{\"choices\":[{\"message\":{\"content\":\"Example reply\"}}]}");
        assertEquals("Example reply",DeepSeekClient.request(good,"Usage: 450 kWh; Tariff: RESIDENT; Bill: 310",true,"test-placeholder"));
        assertEquals("POST",good.getRequestMethod());assertTrue(good.closed);
        assertEquals("Bearer test-placeholder",good.getRequestProperty("Authorization"));
        FakeConnection bad=new FakeConnection(401,"");
        try {DeepSeekClient.request(bad,"test",false,"test-placeholder");fail("Expected HTTP error");}
        catch(DeepSeekClient.ApiException e){assertEquals(401,e.status);}
        assertTrue(bad.closed);
    }
    @Test(expected=JSONException.class) public void emptyReplyRejected() throws Exception {
        DeepSeekClient.parseAdvice(new JSONObject("{\"choices\":[{\"message\":{\"content\":\" \"}}]}"));
    }
    private static final class FakeConnection extends HttpURLConnection {
        final int code;final String body;boolean closed;
        FakeConnection(int code,String body)throws Exception{super(new URL("https://example.invalid/offline"));this.code=code;this.body=body;}
        @Override public OutputStream getOutputStream(){return new ByteArrayOutputStream();}
        @Override public InputStream getInputStream(){return new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8));}
        @Override public int getResponseCode(){return code;}
        @Override public void disconnect(){closed=true;}
        @Override public boolean usingProxy(){return false;}
        @Override public void connect(){}
    }
}
