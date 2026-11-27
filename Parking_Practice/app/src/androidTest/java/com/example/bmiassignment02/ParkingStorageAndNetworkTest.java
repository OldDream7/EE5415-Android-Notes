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

/** 真 SQLite + 假网络连接：不消耗 API 余额，也不会发送数据到外部服务。 */
@RunWith(AndroidJUnit4.class)
public class ParkingStorageAndNetworkTest {
    @Test public void sqliteReplacesSameDayAndOrdersMonth() {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.parkingpractice",context.getPackageName());
        ParkingHistoryRepository repo=ParkingHistoryRepository.get(context);
        String where="day LIKE ?";String[] args={"2099-09-%"};
        repo.getWritableDatabase().delete("daily_fee",where,args); // 只清理练习 App 本测试专用月份。
        try {
            repo.save("2099-09-21",ParkingCalculator.calculate("91","LARGE"));
            repo.save("2099-09-01",ParkingCalculator.calculate("30","SMALL"));
            repo.save("2099-09-11",ParkingCalculator.calculate("151","SMALL"));
            repo.save("2099-09-06",ParkingCalculator.calculate("31","SMALL"));
            repo.save("2099-09-06",ParkingCalculator.calculate("91","SMALL"));
            List<ParkingHistoryRepository.Entry> rows=repo.month("2099-09");
            assertEquals(4,rows.size());
            assertEquals("2099-09-01",rows.get(0).day);assertEquals(0,rows.get(0).fee,0);
            assertEquals("2099-09-06",rows.get(1).day);assertEquals(10,rows.get(1).fee,0);
            assertEquals("2099-09-11",rows.get(2).day);assertEquals(15,rows.get(2).fee,0);
            assertEquals("2099-09-21",rows.get(3).day);assertEquals(16,rows.get(3).fee,0);
            assertTrue(repo.month("2099-09' OR 1=1 --").isEmpty()); // 查询参数不会变成 SQL 代码。
        } finally { repo.getWritableDatabase().delete("daily_fee",where,args); }
    }
    @Test public void requestUsesParkingFieldsAndSelectedLanguage() throws Exception {
        JSONObject en=DeepSeekClient.buildRequest(91,"LARGE",16,false);
        JSONObject zh=DeepSeekClient.buildRequest(91,"LARGE",16,true);
        assertTrue(en.getJSONArray("messages").getJSONObject(0).getString("content").contains("English"));
        assertTrue(zh.getJSONArray("messages").getJSONObject(0).getString("content").contains("简体中文"));
        String data=en.getJSONArray("messages").getJSONObject(1).getString("content");
        assertTrue(data.contains("Minutes: 91"));assertTrue(data.contains("Vehicle type: LARGE"));
        assertTrue(data.contains("Calculated fee: 16.00"));assertFalse(data.contains("BMI"));
    }
    @Test public void fakeHttpChecksHeadersParsingAndCleanup() throws Exception {
        FakeConnection fake=new FakeConnection(200,"{\"choices\":[{\"message\":{\"content\":\"Practice explanation\"}}]}");
        assertEquals("Practice explanation",DeepSeekClient.request(fake,31,"SMALL",5,true,"test-placeholder"));
        assertEquals("POST",fake.getRequestMethod());
        assertEquals("Bearer test-placeholder",fake.getRequestProperty("Authorization"));
        assertTrue(new String(fake.output.toByteArray(),StandardCharsets.UTF_8).contains("Minutes: 31"));
        assertTrue(fake.closed);
    }
    @Test public void httpFailureIsPropagatedAndDisconnected() throws Exception {
        FakeConnection fake=new FakeConnection(401,"");
        try {DeepSeekClient.request(fake,31,"SMALL",5,false,"test-placeholder");fail("Expected HTTP error");}
        catch(DeepSeekClient.ApiException e){assertEquals(401,e.status);}
        assertTrue(fake.closed);
    }
    @Test(expected=JSONException.class) public void blankResponseIsRejected() throws Exception {
        DeepSeekClient.parseAdvice(new JSONObject("{\"choices\":[{\"message\":{\"content\":\"   \"}}]}"));
    }
    private static final class FakeConnection extends HttpURLConnection {
        final int status;final String response;boolean closed;
        final ByteArrayOutputStream output=new ByteArrayOutputStream();
        FakeConnection(int status,String response)throws Exception {
            super(new URL("https://example.invalid/no-real-network"));this.status=status;this.response=response;
        }
        @Override public OutputStream getOutputStream(){return output;}
        @Override public InputStream getInputStream(){return new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8));}
        @Override public int getResponseCode(){return status;}
        @Override public void disconnect(){closed=true;}
        @Override public boolean usingProxy(){return false;}
        @Override public void connect(){}
    }
}
