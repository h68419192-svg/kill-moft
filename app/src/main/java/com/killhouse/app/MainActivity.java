package com.killhouse.app;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.webkit.*;
import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;
import java.io.File;

public class MainActivity extends Activity {
 private WebView webView;
 private WebViewAssetLoader assetLoader;
 private ValueCallback<Uri[]> filePathCallback;
 private static final int FILE_CHOOSER_REQUEST=1001;
 private static final String LIVE_URL="https://kill-moft.pages.dev/";
 private long updateDownloadId=-1;
 private DownloadManager downloadManager;
 private final BroadcastReceiver downloadReceiver=new BroadcastReceiver(){
  @Override public void onReceive(Context c,Intent i){
   if(!DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(i.getAction())||i.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1)!=updateDownloadId)return;
   DownloadManager.Query q=new DownloadManager.Query().setFilterById(updateDownloadId);
   android.database.Cursor cur=downloadManager.query(q);
   if(cur!=null)try{if(cur.moveToFirst()&&cur.getInt(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))==DownloadManager.STATUS_SUCCESSFUL)installDownloadedUpdate();}finally{cur.close();}
  }
 };
 private class UpdateBridge{
  @JavascriptInterface public String getAppVersion(){return BuildConfig.VERSION_NAME;}
  @JavascriptInterface public void downloadUpdate(String raw){runOnUiThread(()->startUpdateDownload(raw));}
 }
 private void startUpdateDownload(String raw){
  try{
   Uri u=Uri.parse(raw);
   if(!"https".equals(u.getScheme())||!"github.com".equals(u.getHost())||!u.getPath().contains("/releases/download/")||!u.getPath().endsWith(".apk"))throw new IllegalArgumentException();
   if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){
    startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));
    webView.evaluateJavascript("window.updateInstallPermissionNeeded&&window.updateInstallPermissionNeeded()",null);return;
   }
   DownloadManager.Request r=new DownloadManager.Request(u).setTitle("به‌روزرسانی کیل مفت").setDescription("در حال دریافت نسخه جدید").setMimeType("application/vnd.android.package-archive").setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,"kill-moft-update.apk");
   downloadManager=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);updateDownloadId=downloadManager.enqueue(r);
   webView.evaluateJavascript("window.updateDownloadStarted&&window.updateDownloadStarted()",null);
  }catch(Exception e){webView.evaluateJavascript("window.updateDownloadFailed&&window.updateDownloadFailed()",null);}
 }
 private void installDownloadedUpdate(){
  try{
   File apk=new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),"kill-moft-update.apk");
   Uri u=FileProvider.getUriForFile(this,getPackageName()+".provider",apk);
   Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(u,"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);
  }catch(Exception e){webView.evaluateJavascript("window.updateDownloadFailed&&window.updateDownloadFailed()",null);}
 }
 @Override protected void onCreate(Bundle b){
  super.onCreate(b);getWindow().setStatusBarColor(android.graphics.Color.rgb(9,11,18));getWindow().setNavigationBarColor(android.graphics.Color.rgb(9,11,18));
  assetLoader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  webView=new WebView(this);webView.setBackgroundColor(android.graphics.Color.rgb(9,11,18));
  WebSettings s=webView.getSettings();s.setJavaScriptEnabled(true);s.setLoadsImagesAutomatically(true);s.setLoadWithOverviewMode(true);s.setUseWideViewPort(true);s.setSupportZoom(false);s.setMediaPlaybackRequiresUserGesture(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setCacheMode(WebSettings.LOAD_DEFAULT);
  webView.addJavascriptInterface(new UpdateBridge(),"KillMoftUpdater");
  webView.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(filePathCallback!=null)filePathCallback.onReceiveValue(null);filePathCallback=cb;try{startActivityForResult(p.createIntent(),FILE_CHOOSER_REQUEST);}catch(Exception e){filePathCallback=null;return false;}return true;}});
  webView.setWebViewClient(new WebViewClientCompat(){
   @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return assetLoader.shouldInterceptRequest(r.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();String h=u.getHost()==null?"":u.getHost();if(h.equals("kill-moft.pages.dev")||h.endsWith(".kill-moft.pages.dev"))return false;if("https".equals(u.getScheme())){startActivity(new Intent(Intent.ACTION_VIEW,u));return true;}return true;}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,android.webkit.WebResourceError e){super.onReceivedError(v,r,e);if(r.isForMainFrame()&&!r.getUrl().toString().startsWith("https://appassets.androidplatform.net/"))v.post(()->v.loadUrl("https://appassets.androidplatform.net/assets/www/index.html"));}
  });
  IntentFilter filter=new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);if(Build.VERSION.SDK_INT>=33)registerReceiver(downloadReceiver,filter,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(downloadReceiver,filter);
  setContentView(webView);webView.loadUrl(LIVE_URL);
 }
 @Override protected void onActivityResult(int rc,int result,Intent data){super.onActivityResult(rc,result,data);if(rc==FILE_CHOOSER_REQUEST&&filePathCallback!=null){Uri[] out=null;if(result==RESULT_OK&&data!=null){if(data.getClipData()!=null){int n=data.getClipData().getItemCount();out=new Uri[n];for(int x=0;x<n;x++)out[x]=data.getClipData().getItemAt(x).getUri();}else if(data.getData()!=null)out=new Uri[]{data.getData()};}filePathCallback.onReceiveValue(out);filePathCallback=null;}}
 @Override public void onBackPressed(){if(webView!=null&&webView.canGoBack())webView.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){try{unregisterReceiver(downloadReceiver);}catch(Exception ignored){}if(webView!=null){webView.destroy();webView=null;}super.onDestroy();}
}