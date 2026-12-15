package br.com.concursosparadani;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.Toast;

public class MainActivity extends Activity {
 private static final String HOME="https://concursos-dani-ia.netlify.app/";
 private WebView web;
 private ValueCallback<Uri[]> chooser;
 private boolean own(Uri u){return "https".equalsIgnoreCase(u.getScheme()) && "concursos-dani-ia.netlify.app".equalsIgnoreCase(u.getHost());}
 private void external(Uri u){if(!"https".equalsIgnoreCase(u.getScheme()))return;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"Nenhum navegador disponível.",Toast.LENGTH_LONG).show();}}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this); setContentView(web);
  WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); s.setCacheMode(WebSettings.LOAD_NO_CACHE); s.setSupportMultipleWindows(false);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return false; if(own(r.getUrl()))return false; external(r.getUrl());return true;}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&!isFinishing())new AlertDialog.Builder(MainActivity.this).setTitle("Não foi possível abrir o aplicativo").setMessage("Confira a conexão à internet e se o site está acessível.").setPositiveButton("Tentar novamente",(d,w)->web.loadUrl(HOME)).setNegativeButton("Fechar",null).show();}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=c;try{startActivityForResult(p.createIntent(),10);return true;}catch(Exception e){chooser=null;c.onReceiveValue(null);return true;}}
  });
  web.setDownloadListener((url,ua,disposition,mime,length)->{Uri u=Uri.parse(url);if("https".equalsIgnoreCase(u.getScheme()))external(u);else Toast.makeText(this,"Para exportar este arquivo, abra o site no Chrome.",Toast.LENGTH_LONG).show();});
  if(state==null || web.restoreState(state)==null)web.loadUrl(HOME);
 }
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);web.saveState(out);}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));chooser=null;}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
