package br.dnacabuloso.studio;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
final class CloudConnection {
 static boolean check() {
  HttpsURLConnection c=null;
  try {
   c=(HttpsURLConnection)new URL("https://xyqgqoomdflnlofjseak.supabase.co/auth/v1/health").openConnection();
   c.setRequestProperty("apikey","sb_publishable__RnBGJ6zQO2Qfzc0x4XoEg_DAEy-Wa6");
   c.setConnectTimeout(8000);c.setReadTimeout(8000);
   c.setInstanceFollowRedirects(false);
   return c.getResponseCode()==200;
  } catch(Exception e){return false;} finally {if(c!=null)c.disconnect();}
 }
}
