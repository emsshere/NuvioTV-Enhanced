package app.presence;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.*;
import java.nio.ByteBuffer;
import java.security.KeyStore;
import java.util.Arrays;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

/** One authenticated record, excluded from backups. No password or access token on disk. */
final class SessionStore {
    private final String ALIAS;
    private final AtomicFile file;
    SessionStore(Context context,String scope){ ALIAS="enhanced.discord."+scope;
        file=new AtomicFile(new File(context.getNoBackupFilesDir(),"enhanced-session-"+scope));
    }
    static final class Grant {
        final long id;
        final byte[] token;
        Grant(long id,byte[] token){this.id=id;this.token=token;}
    }
    private KeyStore store() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        return ks;
    }
    private SecretKey key(boolean create) throws Exception {
        SecretKey existing=(SecretKey)store().getKey(ALIAS,null);
        if(existing!=null) return existing;
        if(!create) throw new IOException("Missing key");
        KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setKeySize(256)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return g.generateKey();
    }
    static byte[] seal(SecretKey key,long app,long id,byte[] token) throws Exception {
        if(id==0 || token.length==0 || token.length>16384) throw new IOException();
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE,key);
        c.updateAAD(ByteBuffer.allocate(16).putLong(app).putLong(id).array());
        byte[] iv=c.getIV();
        if(iv.length!=12) throw new IOException();
        byte[] body=c.doFinal(token);
        return ByteBuffer.allocate(20+body.length).putLong(id).put(iv).put(body).array();
    }
    static Grant open(SecretKey key,long app,byte[] raw) throws Exception {
        if(raw.length<=36 || raw.length>16420) throw new IOException();
        long id=ByteBuffer.wrap(raw).getLong();
        if(id==0) throw new IOException();
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,raw,8,12));
        c.updateAAD(ByteBuffer.allocate(16).putLong(app).putLong(id).array());
        return new Grant(id,c.doFinal(raw,20,raw.length-20));
    }
    Grant load() throws Exception {
        byte[] raw;
        try{raw=file.readFully();}catch(FileNotFoundException missing){return null;}
        return open(key(false),Bridge.APP,raw);
    }
    void save(long id,byte[] token) throws Exception {
        byte[] data=seal(key(true),Bridge.APP,id,token);
        FileOutputStream out=file.startWrite();
        try{out.write(data);file.finishWrite(out);}
        catch(Exception e){file.failWrite(out);throw e;}
        if(!Arrays.equals(data,file.readFully())) throw new IOException();
    }
    boolean forget(){
        file.delete();
        try{store().deleteEntry(ALIAS);}catch(Exception e){return !file.getBaseFile().exists();}
        return true;
    }
}

