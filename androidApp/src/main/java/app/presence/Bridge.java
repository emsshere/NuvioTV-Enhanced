package app.presence;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import com.discord.socialsdk.DiscordSocialSdkInit;
import com.nuvio.app.DiscordDriver;
import com.nuvio.app.DiscordTv;
import com.nuvio.app.TvVideo;
import com.nuvio.app.RpcDesign;
import com.nuvio.app.RpcCards;
import com.nuvio.app.RpcSpec;
import com.nuvio.app.RpcView;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;

// Called on the Android main looper. SDK callbacks use the session counter in presence.cpp.
public final class Bridge implements DiscordDriver {
    static final long APP = 0L; // Replace locally with your application ID.
    private static native void restore(long app,long expected,byte[] token);
    private static native byte[] rotated();
    private static native long savedId();
    private static native void login(long app);
    private PhoneLink phone;
    private static native void acceptPhone(long app,byte[] access,byte[] refresh);
    private static native void device(long app);
    private static native void logout();
    private static native String identity();
    private static native void publish(byte[][] fields,long start,long end);
    private static native int pump();
    private static native void remove();

    private final Activity activity;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final DiscordTv ui = DiscordTv.INSTANCE;
    private SessionStore store;
    private static final RpcCards cards=RpcCards.INSTANCE;
    private RpcDesign design=cards.decode("");
    private long browseStart=0;
    @Override public String readCards(String profileKey){
        if(!key.equals(profileKey) || !valid() || prefs==null) return "";
        return cards.encode(design);
    }
    @Override public boolean saveCards(String profileKey,String raw){
        if(!key.equals(profileKey) || !valid() || prefs==null) return false;
        RpcDesign next=cards.decode(raw);
        if(!cards.encode(next).equals(raw)) return false;
        prefs.edit().putString("cardsV1",raw).apply();
        design=next;
        if(online) { clear(); nextSend=0; }
        return true;
    }
    private SharedPreferences prefs;
    private String key="", account="", last="";
    private boolean loaded, visible, saved, enabled, browse, pause, connecting, online;
    private long deadline, nextSend, anchor;
    private int retries;
    private final Runnable tick=this::step;
    private final Runnable retry=()->{ if (allowed()) start("retry"); };

    public Bridge(Activity activity) { this.activity=activity; }
    private static byte[] utf(String s){ return s.getBytes(StandardCharsets.UTF_8); }
    private static String hash(String key) throws Exception {
        StringBuilder out=new StringBuilder();
        for(byte b: MessageDigest.getInstance("SHA-256").digest(utf(key)))
            out.append(String.format(Locale.ROOT,"%02x",b & 255));
        return out.toString();
    }
    private boolean valid(){ return ui.valid(key); }
    private boolean allowed(){ return visible && valid() && saved && enabled; }
    private void note(String text){ ui.status(text,saved,enabled,browse,pause,connecting); }
    private void clear(){
        if (!last.isEmpty()) remove();
        previous=null; last=""; anchor=0; browseStart=0;
    }
    private void stop(){
        if(phone!=null){ phone.cancelLink(); phone=null; }
        ui.showCode("");
        handler.removeCallbacksAndMessages(null);
        clear();
        if (loaded && (online || connecting)) logout();
        connecting=online=false; account=""; nextSend=0;
    }
    @Override public void dispose(){ stop(); key=""; store=null; prefs=null; }
    @Override public void profile(String next){
        stop();
        key=next; saved=enabled=browse=false; pause=true; retries=0;
        prefs=null; store=null;
        if(!valid()) return;
        try{
            String id=hash(key);
            prefs=activity.getSharedPreferences("rpc-"+id,0);
            store=new SessionStore(activity,id);
            design=cards.decode(prefs.getString("cardsV1",""));
            saved=prefs.getBoolean("linked",false);
            enabled=saved && prefs.getBoolean("share",false);
            browse=prefs.getBoolean("browse",false);
            pause=prefs.getBoolean("pause",true);
            if(allowed()) start("retry"); else note(saved?"Linked · sharing off":"Off");
        }catch(Exception e){ stop(); note("Profile storage unavailable"); }
    }
    @Override public void visible(boolean shown){
        visible=shown;
        if(!shown){
            // The Discord activity can temporarily cover this activity during linking.
            if(!connecting || phone!=null){ stop(); note(saved?"Linked":"Off"); }
            return;
        }
        if(!connecting && allowed() && !online) start("retry");
    }
    @Override public void command(String action){
        if(!visible || !valid() || prefs==null || store==null) return;
        switch(action){
            case "forget":
                stop(); saved=enabled=browse=false; pause=true;
                prefs.edit().clear().putString("cardsV1",cards.encode(design)).apply();
                note(store.forget()?"Off":"Could not delete the saved link"); return;
            case "cancel":
                stop(); enabled=false; prefs.edit().putBoolean("share",false).apply();
                note(saved?"Linked · sharing off":"Off"); return;
            case "share":
                if(!saved) return;
                enabled=!enabled; prefs.edit().putBoolean("share",enabled).apply();
                if(!enabled){ stop(); note("Linked · sharing off"); return; }
                retries=0; start("retry"); return;
            case "browse": browse=!browse; prefs.edit().putBoolean("browse",browse).apply(); break;
            case "pause": pause=!pause; prefs.edit().putBoolean("pause",pause).apply(); break;
            case "qr": case "sdk": case "login": if(!saved) start(action); return;
            case "retry": if(allowed()){ retries=0; start(action); } return;
            default: return;
        }
        if(online){ clear(); nextSend=0; }
        note(online?account:(enabled?"Reconnecting":"Linked · sharing off"));
    }
    private void start(String action){
        stop();
        if(!visible || !valid()) return;
        try{
            if(!loaded){
                System.loadLibrary("discord_partner_sdk");
                System.loadLibrary("presence");
                DiscordSocialSdkInit.setEngineActivity(activity);
                loaded=true;
            }
            connecting=true;
            deadline=SystemClock.elapsedRealtime()+("retry".equals(action)?45000L:180000L);
            if("retry".equals(action)){
                SessionStore.Grant grant=store.load();
                if(grant==null) throw new IllegalStateException();
                try{restore(APP,grant.id,grant.token);}
                finally{Arrays.fill(grant.token,(byte)0);}
                note("Reconnecting…");
            }else if("qr".equals(action)){
                phoneSignIn();
                return;
            }else if("sdk".equals(action)){
                note("Waiting for the Discord pairing screen…");
                device(APP);
            }else{ note("Approve the request in Discord"); login(APP); }
            handler.post(tick);
        }catch(Exception | LinkageError e){
            stop(); note("Cannot start Discord. Try TV sign-in or unlink and reconnect.");
        }
    }
    private void phoneSignIn(){
        note("Requesting a one-time code…");
        phone=new PhoneLink(handler,new PhoneLink.Events(){
            public void show(String code){
                if(!valid() || !visible){stop();return;}
                note("Waiting for approval");
                ui.showCode(code);
            }
            public void authorized(byte[] access,byte[] refresh){
                if(!valid() || !visible){stop();return;}
                phone=null;
                ui.showCode("");
                deadline=SystemClock.elapsedRealtime()+45000L;
                note("Connecting to Discord…");
                acceptPhone(APP,access,refresh);
                handler.post(tick);
            }
            public void ended(String message,boolean useSdk){
                if(!valid() || !visible){stop();return;}
                if(useSdk) start("sdk");
                else {stop();note(message);}
            }
        });
        phone.start();
    }
    private void failed(){
        stop();
        if(allowed() && retries<4){
            handler.postDelayed(retry,5000L << retries++);
            note("Discord offline · retrying");
        }else note(saved?"Connection failed · retry or unlink":"Link failed · try Discord on this TV");
    }
    private void step(){
        if(!valid()){ stop(); return; }
        try{
            int result=pump();
            String who=identity();
            if(who==null || "!".equals(who)){ failed(); return; }
            byte[] updated=rotated();
            if(updated!=null){
                try{ store.save(savedId(),updated); }
                finally{ Arrays.fill(updated,(byte)0); }
                saved=true; prefs.edit().putBoolean("linked",true).apply();
            }
            long now=SystemClock.elapsedRealtime();
            if(who.isEmpty()){
                if(online || now>=deadline){ failed(); return; }
            }else{
                if(!saved){ failed(); return; }
                connecting=false; online=true; account=who; retries=0;
                if(!allowed()){ stop(); note(enabled?"Linked":"Linked · sharing off"); return; }
                if(result<0){ last=""; nextSend=now+12000; note("Update failed · retrying"); }
                else if(result>0) note(account+" · sharing");
                else if(last.isEmpty() && now>=nextSend) note(account+" · connected");
                send(now);
            }
            handler.postDelayed(tick,online?200L:60L);
        }catch(Exception | LinkageError e){ stop(); note("Discord error · reconnect"); }
    }
    private static String clean(String s){
        StringBuilder out=new StringBuilder();
        int size=0;
        for(int i=0;i<s.length();){
            int cp=s.codePointAt(i); i+=Character.charCount(cp);
            if(Character.isISOControl(cp)) continue;
            size+=cp<128?1:cp<2048?2:cp<65536?3:4;
            if(size>126) break;
            out.appendCodePoint(cp);
        }
        return out.toString().trim();
    }
    private static String text(String raw){
        if(raw==null || raw.contains("://") || raw.toLowerCase(Locale.ROOT).contains("magnet:")) return "";
        return clean(raw.replace("&amp;","&").replace("&apos;","'").replace("&#39;","'")
            .replace("&quot;","\"").replace('\n',' ').replace('\r',' '));
    }
    private static String genres(TvVideo video){
        java.util.List<String> values=new java.util.ArrayList<>();
        java.util.Set<String> used=new java.util.HashSet<>();
        for(String genre:video.getGenres()){
            String value=text(genre);
            if(!value.isEmpty() && used.add(value.toLowerCase(Locale.ROOT))) values.add(value);
            if(values.size()==3) break;
        }
        return String.join(" · ",values);
    }
    // Only public catalog IDs are used. Never pass through provider links or source IDs.
    private static String findIt(TvVideo video,String name){
        String id=video.getMediaId();
        String imdb=video.getImdb();
        if(id.matches("tt[0-9]{5,12}(:[0-9]+){0,2}")) imdb=id.split(":")[0];
        if(imdb.matches("tt[0-9]{5,12}")) return "https://www.imdb.com/title/"+imdb+"/";
        boolean movie="movie".equals(video.getKind());
        if(id.matches("tmdb:[0-9]{1,10}(:[0-9]+){0,2}") && (movie || "series".equals(video.getKind())))
            return "https://www.themoviedb.org/"+(movie?"movie/":"tv/")+id.split(":")[1];
        if(id.matches("mal:[0-9]{1,10}")) return "https://myanimelist.net/anime/"+id.substring(4);
        if(id.matches("kitsu:[0-9]{1,10}")) return "https://kitsu.app/anime/"+id.substring(6);
        try{
            return "https://www.imdb.com/find/?s=tt&q="+java.net.URLEncoder.encode(name,"UTF-8");
        }catch(java.io.UnsupportedEncodingException impossible){return "";}
    }

    private TvVideo previous;
    private void send(long now){
        if(!allowed()){ clear(); return; }
        TvVideo video=ui.snapshot(key);
        boolean paused=video!=null && video.getPaused();
        boolean movie=video!=null && "movie".equals(video.getKind());
        int slot=video==null ? 0 : (movie?1:2)+(paused?2:0);
        RpcSpec spec=design.getCards().get(slot);
        if(!spec.getEnabled() || (video==null && !browse) || (paused && !pause) ||
                (video!=null && video.getName().isEmpty())) { clear(); return; }
        if(video!=null) browseStart=0;
        if(now<nextSend || (video==previous && !last.isEmpty())) return;
        String name=video==null?"":text(video.getName());
        if(video!=null && name.isEmpty()){clear();return;}
        long pos=video==null?0:video.getPosition(),duration=video==null?0:video.getDuration();
        RpcView card=cards.render(spec,slot,name,video==null?"":text(video.getState()),
            video==null?"":video.getYear(),video==null?"":genres(video),video==null?"":video.getPoster(),
            video==null?"":findIt(video,name),pos,duration);
        long start=0,end=0,seconds=System.currentTimeMillis()/1000;
        if(video==null && "Elapsed".equals(card.getTimer())){
            if(browseStart==0) browseStart=seconds;
            start=browseStart;
        }else if(video!=null && !paused && pos>=0 && pos<=604800000L){
            if("Elapsed".equals(card.getTimer())) start=seconds-pos/1000;
            if("Progress".equals(card.getTimer()) && duration>pos && duration<=604800000L){
                start=seconds-pos/1000;
                end=start+duration/1000;
            }
        }
        String[] parts={card.getKind(),card.getName(),card.getDetails(),card.getState(),card.getArt(),
            card.getArtText(),card.getBadge(),card.getBadgeText(),card.getLabel(),card.getUrl(),
            card.getLabel2(),card.getUrl2()};
        String id=String.join("\n",parts)+"\n"+(end==0?0:end-start);
        previous=video;
        if(id.equals(last) && Math.abs(start-anchor)<5) return;
        if(!allowed()) return;
        byte[][] payload=new byte[parts.length][];
        for(int i=0;i<parts.length;i++) payload[i]=utf(parts[i]);
        publish(payload,start,end);
        last=id; anchor=start; nextSend=now+5000;
    }
}
