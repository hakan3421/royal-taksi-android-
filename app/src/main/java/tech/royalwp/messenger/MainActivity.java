package tech.royalwp.messenger;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  private static final String BASE = "https://royalwp.tech";
  private final ExecutorService io = Executors.newSingleThreadExecutor();
  private String cookie="", accountId="", jid="";
  private LinearLayout root, body, header;
  private TextView status;
  private EditText composer;
  private JSONArray accounts = new JSONArray();

  @Override public void onCreate(Bundle b){ super.onCreate(b); showLogin(); }
  private void shell(String title){
    root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,18,18,18); root.setBackgroundColor(Color.rgb(247,248,250));
    header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setOrientation(0);
    TextView brand=txt(title,22,true); header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    status=txt("Royal Taksi • Güvenli bağlantı",12,false); status.setTextColor(Color.GRAY);
    root.addView(header); root.addView(status); body=new LinearLayout(this); body.setOrientation(1); body.setPadding(0,18,0,0);
    ScrollView sc=new ScrollView(this); sc.addView(body); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
  }
  private TextView txt(String s,int size,boolean bold){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);if(bold)t.setTypeface(null,1);t.setTextColor(Color.rgb(25,35,48));t.setPadding(4,10,4,10);return t; }
  private Button btn(String s,Runnable r){ Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());return b; }
  private EditText field(String hint,int type){ EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setInputType(type);body.addView(e);return e; }
  private void work(Callable<String> c, java.util.function.Consumer<String> done){ status.setText("Bağlanıyor…");io.submit(()->{String out;try{out=c.call();}catch(Exception e){out="ERR:"+e.getMessage();}String x=out;runOnUiThread(()->{status.setText(x.startsWith("ERR:")?x.substring(4):"Bağlantı hazır");done.accept(x);});}); }
  private String request(String path,String method,String data)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(BASE+path).openConnection();c.setRequestMethod(method);c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestProperty("Accept","application/json");if(!cookie.isEmpty())c.setRequestProperty("Cookie",cookie);
    if(data!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");try(OutputStream o=c.getOutputStream()){o.write(data.getBytes(StandardCharsets.UTF_8));}}
    int code=c.getResponseCode();String sc=c.getHeaderField("Set-Cookie");if(sc!=null&&sc.contains("panel_session="))cookie=sc.split(";",2)[0];
    InputStream in=code<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();if(in!=null){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);in.close();}String text=out.toString("UTF-8");c.disconnect();if(code>=400)throw new Exception(text.isEmpty()?"HTTP "+code:text);return text;
  }
  private void showLogin(){shell("Royal Taksi");body.addView(txt("WhatsApp hesap yönetimi",18,true));body.addView(txt("Sunucu: royalwp.tech",14,false));EditText p=field("Panel şifresi",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);body.addView(btn("Giriş yap",()->{try{String json=new JSONObject().put("password",p.getText().toString()).toString();work(()->request("/api/login","POST",json),x->{if(!x.startsWith("ERR:"))loadAccounts();});}catch(Exception e){status.setText(e.getMessage());}}));body.addView(txt("Şifren yalnızca giriş isteğinde kullanılır; APK içine gömülmez.",12,false)); }
  private void loadAccounts(){work(()->request("/api/accounts","GET",null),x->{if(x.startsWith("ERR:")){showLogin();return;}try{accounts=new JSONArray(x);showAccounts();}catch(Exception e){status.setText("Hesap verisi okunamadı");}});}
  private void showAccounts(){shell("Royal Taksi • Hesaplar");body.addView(btn("＋ Yeni WhatsApp hesabı",()->addAccount()));for(int i=0;i<accounts.length();i++){JSONObject a=accounts.optJSONObject(i);if(a==null)continue;String id=a.optString("id"),name=a.optString("name"),phone=a.optString("phone"),st=a.optString("status");LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(12,8,12,8);card.setBackgroundColor(Color.WHITE);TextView label=txt(name+"\n"+(phone.isEmpty()?"Numara bekleniyor":phone)+" • "+st,16,true);card.addView(label);card.addView(btn("Sohbetleri aç",()->{accountId=id;loadChats();}));if("qr".equals(st)&&!a.isNull("qr")){card.addView(txt("QR metni hazır. QR eşleştirme ekranını açın:",12,false));card.addView(btn("QR kod bilgisini göster",()->showQrText(a.optString("qr"))));}body.addView(card);}}
  private void addAccount(){EditText n=new EditText(this);n.setHint("Hesap adı (örn. Royal 01)");new AlertDialog.Builder(this).setTitle("WhatsApp hesabı ekle").setView(n).setNegativeButton("Vazgeç",null).setPositiveButton("Ekle",(d,w)->{try{String data=new JSONObject().put("name",n.getText().toString()).toString();work(()->request("/api/accounts","POST",data),x->{if(!x.startsWith("ERR:"))loadAccounts();});}catch(Exception e){status.setText(e.getMessage());}}).show();}
  private void showQrText(String qr){
    try {
      String raw=qr.substring(qr.indexOf(',')+1); byte[] bytes=Base64.decode(raw,Base64.DEFAULT);
      Bitmap bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
      ImageView image=new ImageView(this); image.setImageBitmap(bmp); image.setAdjustViewBounds(true); image.setPadding(18,18,18,18);
      new AlertDialog.Builder(this).setTitle("WhatsApp QR kodu").setView(image).setMessage("WhatsApp uygulamasında Bağlı cihazlar > Cihaz bağla bölümünü açıp bu kodu okut.").setPositiveButton("Tamam",null).show();
    } catch(Exception e){new AlertDialog.Builder(this).setTitle("QR henüz hazır değil").setMessage("Hesap QR kodu bekleniyor. Birkaç saniye sonra hesapları yenile.").setPositiveButton("Yenile",(d,w)->loadAccounts()).show();}
  }
  private void loadChats(){work(()->request("/api/chats?account="+URLEncoder.encode(accountId,"UTF-8"),"GET",null),x->{if(x.startsWith("ERR:"))return;try{JSONArray rows=new JSONArray(x);showChats(rows);}catch(Exception e){status.setText("Sohbetler okunamadı");}});}
  private void showChats(JSONArray rows){shell("Sohbetler");body.addView(btn("← Hesaplara dön",()->loadAccounts()));for(int i=0;i<rows.length();i++){JSONObject c=rows.optJSONObject(i);if(c==null)continue;String who=c.optString("name"),chatJid=c.optString("jid"),last=c.optString("last_text");body.addView(btn(who+"  •  "+last,()->{jid=chatJid;loadMessages();}));}}
  private void loadMessages(){work(()->request("/api/messages?account="+enc(accountId)+"&jid="+enc(jid),"GET",null),x->{if(x.startsWith("ERR:"))return;try{showMessages(new JSONArray(x));}catch(Exception e){status.setText("Mesajlar okunamadı");}});}
  private String enc(String s){try{return URLEncoder.encode(s,"UTF-8");}catch(Exception e){return s;}}
  private void showMessages(JSONArray rows){shell("Mesajlar");body.addView(btn("← Sohbetlere dön",()->loadChats()));for(int i=0;i<rows.length();i++){JSONObject m=rows.optJSONObject(i);if(m!=null)body.addView(txt((m.optBoolean("from_me")?"Ben: ":"Karşı taraf: ")+m.optString("text"),14,false));}composer=new EditText(this);composer.setHint("Mesaj yaz…");body.addView(composer);body.addView(btn("Gönder",()->{String text=composer.getText().toString().trim();if(text.isEmpty())return;try{String data=new JSONObject().put("accountId",accountId).put("jid",jid).put("text",text).toString();work(()->request("/api/send","POST",data),x->{if(!x.startsWith("ERR:")){composer.setText("");loadMessages();}});}catch(Exception e){status.setText(e.getMessage());}}));}
  @Override public void onBackPressed(){if(!accountId.isEmpty()){accountId="";loadAccounts();}else super.onBackPressed();}
  @Override protected void onDestroy(){io.shutdownNow();super.onDestroy();}
}
