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
    if(rows.length()==0||rows.getJSONObject(0).getLong("version_code")<=installed){if(manual)AppUpdates.notify(a,"Nenhuma atualização disponível");return;}
    JSONObject row=rows.getJSONObject(0);String link=row.getString("apk_url");
    if(!link.equals("https://github.com/gocalvestec-stack/DNA_CABULOSO-/releases/latest/download/DNA-CABULOSO.apk")&&!link.startsWith("https://github.com/gocalvestec-stack/DNA_CABULOSO-/releases/download/"))throw new java.io.IOException("Link inválido");
    a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;new AlertDialog.Builder(a).setTitle("Atualização disponível").setMessage("Versão "+row.optString("version_name")+". Baixe e confirme a instalação no Android.").setNegativeButton("Depois",null).setPositiveButton("Atualizar",(d,x)->{try{download(a,link);}catch(Exception e){AppUpdates.notify(a,"Não foi possível abrir o download");}}).show();});
   }catch(Exception e){if(manual)AppUpdates.notify(a,"Não foi possível consultar atualizações");}finally{if(c!=null)c.disconnect();}
  }).start();
 }
 static void download(Activity a,String link){
  android.app.DownloadManager dm=(android.app.DownloadManager)a.getSystemService(android.content.Context.DOWNLOAD_SERVICE);
  android.app.DownloadManager.Request req=new android.app.DownloadManager.Request(Uri.parse(link));
  req.setTitle("DNA_CABULOSO - Atualização").setMimeType("application/vnd.android.package-archive").setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setDestinationInExternalFilesDir(a,android.os.Environment.DIRECTORY_DOWNLOADS,"DNA-"+System.currentTimeMillis()+".apk");
  long id=dm.enqueue(req);
  android.app.ProgressDialog progress=new android.app.ProgressDialog(a);progress.setTitle("Atualizando DNA_CABULOSO");progress.setMessage("Baixando atualização…");progress.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);progress.setMax(100);progress.setCancelable(false);progress.setButton(android.content.DialogInterface.BUTTON_NEGATIVE,"Cancelar",(d,w)->dm.remove(id));progress.show();
  android.os.Handler h=new android.os.Handler(android.os.Looper.getMainLooper());h.post(new Runnable(){public void run(){if(a.isFinishing()||a.isDestroyed())return;try(android.database.Cursor c=dm.query(new android.app.DownloadManager.Query().setFilterById(id))){if(c==null||!c.moveToFirst()){progress.dismiss();return;}int status=c.getInt(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS));long total=c.getLong(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES));long done=c.getLong(c.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));if(total>0)progress.setProgress((int)(100*done/total));if(status==android.app.DownloadManager.STATUS_SUCCESSFUL){progress.dismiss();Uri uri=dm.getUriForDownloadedFile(id);if(uri==null)throw new IllegalStateException("Arquivo indisponível");Intent install=new Intent(Intent.ACTION_VIEW);install.setDataAndType(uri,"application/vnd.android.package-archive");install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(install);return;}if(status==android.app.DownloadManager.STATUS_FAILED){progress.dismiss();AppUpdates.notify(a,"Falha no download da atualização");return;}h.postDelayed(this,500);}catch(Exception e){progress.dismiss();AppUpdates.notify(a,"Não foi possível instalar. Verifique a permissão de instalação de apps desconhecidos.");}}});
 }
 static void notify(Activity a,String msg){a.runOnUiThread(()->Toast.makeText(a,msg,Toast.LENGTH_LONG).show());}
}
