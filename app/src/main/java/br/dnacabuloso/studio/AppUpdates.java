package br.dnacabuloso.studio;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
final class AppUpdates {
 static void check(Activity a,boolean manual) {
  new Thread(()->{
   HttpsURLConnection c=null;
   try {
    c=(HttpsURLConnection)new URL("https://xyqgqoomdflnlofjseak.supabase.co/rest/v1/app_update?id=eq.1&select=version_code,version_name,apk_url").openConnection();
    c.setRequestProperty("apikey","sb_publishable__RnBGJ6zQO2Qfzc0x4XoEg_DAEy-Wa6");c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setInstanceFollowRedirects(false);
    if(c.getResponseCode()!=200)throw new java.io.IOException("HTTP "+c.getResponseCode());
    ByteArrayOutputStream b=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(b.size()+n>65536)throw new java.io.IOException("Resposta grande");b.write(buf,0,n);}}
    JSONArray rows=new JSONArray(b.toString("UTF-8"));long installed=a.getPackageManager().getPackageInfo(a.getPackageName(),0).getLongVersionCode();
    if(rows.length()==0||rows.getJSONObject(0).getLong("version_code")<=installed){if(manual)notify(a,"Nenhuma atualização disponível");return;}
    JSONObject row=rows.getJSONObject(0);String link=row.getString("apk_url");
    if(!link.equals("https://github.com/gocalvestec-stack/DNA_CABULOSO-/releases/latest/download/DNA-CABULOSO.apk")&&!link.startsWith("https://github.com/gocalvestec-stack/DNA_CABULOSO-/releases/download/"))throw new java.io.IOException("Link inválido");
    a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;new AlertDialog.Builder(a).setTitle("Atualização disponível").setMessage("Versão "+row.optString("version_name")+". Baixe e confirme a instalação no Android.").setNegativeButton("Depois",null).setPositiveButton("Atualizar",(d,x)->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(link)));}catch(Exception e){notify(a,"Não foi possível abrir o download");}}).show();});
   }catch(Exception e){if(manual)notify(a,"Não foi possível consultar atualizações");}finally{if(c!=null)c.disconnect();}
  }).start();
 }
 static void notify(Activity a,String msg){a.runOnUiThread(()->Toast.makeText(a,msg,Toast.LENGTH_LONG).show());}
}
