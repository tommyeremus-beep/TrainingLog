package com.tommy.traininglog;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
public class Main extends Activity {
 private String pending;
 public void onCreate(Bundle state){
  super.onCreate(state);
  FrameLayout root=new FrameLayout(this);
  if(android.os.Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,i)->{
    android.graphics.Insets edges=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime()|WindowInsets.Type.displayCutout());
    v.setPadding(edges.left,edges.top,edges.right,edges.bottom);
    return WindowInsets.CONSUMED;
   });
  }
  WebView w=new WebView(this);
  root.addView(w); setContentView(root);
  WebSettings s=w.getSettings();
  s.setDomStorageEnabled(true); s.setJavaScriptEnabled(true);
  s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setBlockNetworkLoads(true);
  w.setWebChromeClient(new WebChromeClient());
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
  });
  w.addJavascriptInterface(this,"TrainingFiles");
  try(InputStream in=getAssets().open("index.html");ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buf=new byte[4096];int n;
   while((n=in.read(buf))!=-1)out.write(buf,0,n);
   w.loadDataWithBaseURL("https://training.invalid/",out.toString("UTF-8"),"text/html","UTF-8",null);
  }catch(IOException e){throw new IllegalStateException(e);}
 }
 @JavascriptInterface public void exportCSV(String csv){
  runOnUiThread(()->{
   pending=csv;
   startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/csv").putExtra(Intent.EXTRA_TITLE,"TrainingLog.csv"),1);
  });
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==1&&result==RESULT_OK&&data!=null){
   try(OutputStream o=getContentResolver().openOutputStream(data.getData())){o.write(pending.getBytes("UTF-8"));}
   catch(Exception e){Toast.makeText(this,"Export failed. Please try again.",Toast.LENGTH_LONG).show();}
  }
  pending=null;
 }
}
