#define DISCORDPP_IMPLEMENTATION
#include "discordpp.h"
#include <jni.h>
#include <memory>
#include <string>

namespace {
// Access and callbacks run exclusively on Android's main looper.
using Client = discordpp::Client;
using Result = discordpp::ClientResult;
std::unique_ptr<Client> client;
uint64_t session=0, generation=0, pinned=0;
std::string refresh, account;
bool pairing=false, deviceMode=false;
bool failed=false, connecting=false, dirty=false, refreshing=false, mismatch=false;
int result=0;

std::string bytes(JNIEnv* e, jbyteArray a){
    std::string s(e->GetArrayLength(a),' ');
    if(!s.empty()) e->GetByteArrayRegion(a,0,s.size(),reinterpret_cast<jbyte*>(s.data()));
    return s;
}
bool verified(){
    if(!client || failed || !connecting || client->GetStatus()!=Client::Status::Ready) return false;
    auto user=client->GetCurrentUserV2();
    if(!user || !user->Id()) return false;
    if(pinned && pinned!=user->Id()){mismatch=failed=true;return false;}
    if(account.empty()){
        pinned=user->Id();
        account="@"+std::string(user->Username())+" ("+std::to_string(pinned)+")";
    }
    return true;
}
void reset(){
    ++session; ++generation;
    if(client && pairing) {
        if(deviceMode) client->AbortGetTokenFromDevice();
        else client->AbortAuthorize();
    }
    deviceMode=false;
    pairing=false;
    if(pinned && verified()) client->ClearRichPresence();
    if(client && connecting) client->Disconnect();
    client.reset();
    refresh.clear();account.clear();pinned=0;
    failed=connecting=dirty=refreshing=mismatch=false;result=0;
}
auto exchange(uint64_t ticket){
    return [ticket](Result r, std::string access, std::string next,
                    discordpp::AuthorizationTokenType type,int32_t,std::string){
        if(ticket!=session || failed) return;
        pairing=false;
        refreshing=false;
        if(!r.Successful() || access.empty()){failed=true;return;}
        if(!next.empty()){refresh=next;dirty=true;}
        client->UpdateToken(type,access,[ticket](Result update){
            if(ticket!=session || failed) return;
            if(!update.Successful()){failed=true;return;}
            if(!connecting){connecting=true;client->Connect();}
        });
    };
}
void renew(uint64_t app){
    if(refreshing || failed) return;
    if(refresh.empty()){failed=true;return;}
    refreshing=true;
    client->RefreshToken(app,refresh,exchange(session));
}
void prepare(uint64_t app){
    reset();
    auto ticket=session;
    client=std::make_unique<Client>();
    client->SetTokenExpirationCallback([ticket,app](){
        if(ticket==session) renew(app);
    });
}
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_restore(
    JNIEnv* env,jclass,jlong app,jlong expected,jbyteArray token){
    prepare(app);
    pinned=static_cast<uint64_t>(expected);
    if(!pinned){failed=true;return;}
    refresh=bytes(env,token);
    renew(app);
}
extern "C" JNIEXPORT jlong JNICALL Java_app_presence_Bridge_savedId(JNIEnv*,jclass){
    return mismatch?0:static_cast<jlong>(pinned);
}
// New grants wait for a verified identity. Rotations keep the previously verified ID.
extern "C" JNIEXPORT jbyteArray JNICALL Java_app_presence_Bridge_rotated(JNIEnv* env,jclass){
    if(!dirty || !pinned || mismatch) return nullptr;
    auto out=env->NewByteArray(refresh.size());
    if(out){
        env->SetByteArrayRegion(out,0,refresh.size(),reinterpret_cast<const jbyte*>(refresh.data()));
        dirty=false;
    }
    return out;
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_acceptPhone(
    JNIEnv* env,jclass,jlong app,jbyteArray access,jbyteArray next){
    prepare(app);
    auto ticket=session;
    refresh=bytes(env,next);
    dirty=true;
    client->UpdateToken(discordpp::AuthorizationTokenType::Bearer,bytes(env,access),[ticket](Result update){
        if(ticket!=session || failed) return;
        if(!update.Successful()){failed=true;return;}
        connecting=true;
        client->Connect();
    });
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_device(JNIEnv*,jclass,jlong app){
    prepare(app);
    discordpp::DeviceAuthorizationArgs args{};
    args.SetClientId(app);
    args.SetScopes(Client::GetDefaultPresenceScopes());
    deviceMode=pairing=true;
    client->GetTokenFromDevice(args,exchange(session));
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_login(JNIEnv*,jclass,jlong app){
    prepare(app);
    auto ticket=session;
    auto verifier=client->CreateAuthorizationCodeVerifier();
    discordpp::AuthorizationArgs args{};
    args.SetClientId(app);
    args.SetScopes(Client::GetDefaultPresenceScopes());
    args.SetCodeChallenge(verifier.Challenge());
    pairing=true;

    client->Authorize(args,
        [ticket,app,secret=verifier.Verifier()]
        (Result r,std::string code,std::string redirectUri){
            if(ticket!=session || failed) return;
            pairing=false;
            if(!r.Successful() || code.empty()){
                failed=true;
                return;
            }
            client->GetToken(app,code,secret,
                redirectUri,exchange(ticket));
        });

}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_logout(JNIEnv*,jclass){reset();}
extern "C" JNIEXPORT jstring JNICALL Java_app_presence_Bridge_identity(JNIEnv* env,jclass){
    if(verified()) return env->NewStringUTF(account.c_str());
    if(mismatch) return env->NewStringUTF("!");
    return failed?nullptr:env->NewStringUTF("");
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_publish(
    JNIEnv* env,jclass,jbyteArray name,jbyteArray subtitle,jbyteArray image,jbyteArray link,jlong start,jlong end){
    auto seq=++generation;
    if(!verified()){result=-1;return;}
    result=0;
    discordpp::Activity activity;
    activity.SetType(discordpp::ActivityTypes::Watching);
    auto title=bytes(env,name),state=bytes(env,subtitle),url=bytes(env,image);
    activity.SetName("Nuvio TV Enhanced");
    if(title.size()<2) title="Watching "+title;
    activity.SetDetails(title);
    auto destination=bytes(env,link);
    const bool project=destination=="https://github.com/emsshere/NuvioTV-Enhanced";
    if(project || destination.rfind("https://www.imdb.com/",0)==0 ||
        destination.rfind("https://www.themoviedb.org/",0)==0 ||
        destination.rfind("https://myanimelist.net/anime/",0)==0 ||
        destination.rfind("https://kitsu.app/anime/",0)==0){
        discordpp::ActivityButton button;
        button.SetLabel(project ? "NuvioTV on GitHub" : "👀FindIt");
        button.SetUrl(destination);
        activity.AddButton(button);
    }
    if(state.size()>=2 && state!=title) activity.SetState(state);
    if(!url.empty()){
        discordpp::ActivityAssets assets;
        assets.SetLargeImage(url);
        assets.SetLargeText(project ? std::string("Nuvio TV Enhanced") : title);
        if(url.rfind("https://image.tmdb.org/",0)==0){
            assets.SetSmallImage("https://raw.githubusercontent.com/emsshere/NuvioTV-Enhanced/ff7de83652ca38c69971384ee6f371f9672e5d08/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png");
            assets.SetSmallText("Nuvio TV Enhanced");
        }
        activity.SetAssets(assets);
    }
    if(start>0){
        discordpp::ActivityTimestamps times;
        times.SetStart(start);
        if(end>start) times.SetEnd(end);
        activity.SetTimestamps(times);
    }
    client->UpdateRichPresence(activity,[seq](Result r){
        if(seq==generation) result=r.Successful()?1:-1;
    });
}
extern "C" JNIEXPORT jint JNICALL Java_app_presence_Bridge_pump(JNIEnv*,jclass){
    discordpp::RunCallbacks();
    int value=result;result=0;return value;
}
extern "C" JNIEXPORT void JNICALL Java_app_presence_Bridge_remove(JNIEnv*,jclass){
    ++generation;result=0;
    if(verified()) client->ClearRichPresence();
}

