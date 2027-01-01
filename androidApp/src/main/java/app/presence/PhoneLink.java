package app.presence;

import android.os.Handler;
import android.os.SystemClock;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

// Public OAuth device grant. The phone sees only the short-lived user code.
// Never log a response, follow redirects, or persist pending grants.
final class PhoneLink extends Thread {
    interface Events {
        void show(String code);
        void authorized(byte[] access, byte[] refresh);
        void ended(String message, boolean useSdk);
    }
    private final Handler main;
    private final Events events;
    private volatile boolean cancelled;
    PhoneLink(Handler main, Events events) {
        super("DiscordDeviceLink");
        this.main=main; this.events=events;
    }
    void cancelLink(){ cancelled=true; interrupt(); }
    private void post(Runnable action){ main.post(()->{ if(!cancelled) action.run(); }); }
    private JSONObject request(String suffix,String args) throws Exception {
        HttpsURLConnection c=(HttpsURLConnection)new URL("https://discord.com/api/v10/oauth2/"+suffix).openConnection();
        try {
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setConnectTimeout(8000);
            c.setReadTimeout(10000);
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
            c.setDoOutput(true);
            byte[] data=("client_id="+Bridge.APP+"&"+args).getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(data.length);
            try(OutputStream stream=c.getOutputStream()){ stream.write(data); }
            int status=c.getResponseCode();
            if(status==429) return new JSONObject().put("error","slow_down");
            if(status!=200 && status!=400 && status!=401 && status!=403) throw new java.io.IOException();
            try(InputStream stream=status==200?c.getInputStream():c.getErrorStream()){
                if(stream==null) throw new java.io.IOException();
                ByteArrayOutputStream body=new ByteArrayOutputStream();
                byte[] tmp=new byte[2048];
                for(int n;(n=stream.read(tmp))!=-1;){
                    if(cancelled || body.size()+n>65536) throw new java.io.IOException();
                    body.write(tmp,0,n);
                }
                JSONObject result=new JSONObject(body.toString("UTF-8"));
                if(status!=200 && !result.has("error")) throw new java.io.IOException();
                return result;
            }
        }finally{c.disconnect();}
    }
    @Override public void run(){
        boolean issued=false;
        try{
            JSONObject response=request("device/authorize","scope=openid%20sdk.social_layer_presence");
            if("slow_down".equals(response.optString("error"))){
                post(()->events.ended("Please wait before requesting another code.",false));return;
            }
            String user=response.getString("user_code");
            String device=response.getString("device_code");
            if(!user.matches("[A-Za-z0-9-]{4,24}") || device.isEmpty()) throw new java.io.IOException();
            int interval=Math.max(5,response.optInt("interval",5));
            long end=SystemClock.elapsedRealtime()+Math.min(300,response.getInt("expires_in"))*1000L;
            issued=true;
            post(()->events.show(user));
            while(!cancelled && SystemClock.elapsedRealtime()<end){
                Thread.sleep(Math.min(interval*1000L,Math.max(1L,end-SystemClock.elapsedRealtime())));
                if(cancelled || SystemClock.elapsedRealtime()>=end) break;
                JSONObject token=request("token","grant_type=urn%3Aietf%3Aparams%3Aoauth%3Agrant-type%3Adevice_code&device_code="+URLEncoder.encode(device,"UTF-8"));
                if(cancelled || SystemClock.elapsedRealtime()>=end) break;
                String error=token.optString("error");
                if(error.equals("authorization_pending")) continue;
                if(error.equals("slow_down")){interval+=5;continue;}
                if(error.equals("access_denied")){post(()->events.ended("Approval declined.",false));return;}
                if(error.equals("expired_token")) break;
                if(!error.isEmpty() || !"bearer".equalsIgnoreCase(token.optString("token_type"))) throw new java.io.IOException();
                byte[] a=token.getString("access_token").getBytes(StandardCharsets.UTF_8);
                byte[] r=token.getString("refresh_token").getBytes(StandardCharsets.UTF_8);
                if(a.length==0 || r.length==0) throw new java.io.IOException();
                main.post(()->{
                    try{ if(!cancelled) events.authorized(a,r); }
                    finally{java.util.Arrays.fill(a,(byte)0); java.util.Arrays.fill(r,(byte)0);}
                });
                return;
            }
            post(()->events.ended("Code expired. Request a new one.",false));
        }catch(Exception e){
            final boolean fallback=!issued;
            post(()->events.ended("Phone connection failed. Try again.",fallback));
        }
    }
}
