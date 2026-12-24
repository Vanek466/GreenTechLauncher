package com.greentech.launcher;

import android.Manifest;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private DownloadManager dm;
    private long currentId = -1;
    private String currentFile;
    private File currentOut;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final String[] GAME_PKGS = {
            "com.example.crmp",
            "com.crmp.mobile",
            "com.crmp.android",
            "com.samp.mobile",
            "com.rockstargames.gtasa"
    };

    private static final String FILE_PROVIDER_AUTH = "com.greentech.launcher.provider";
    private static final String OBB_DEST = "/storage/emulated/0/Android/obb/com.rockstargames.gtasa/main.obb";
    private static final String CR_MAP_DIR = "/storage/emulated/0/Android/data/com.example.crmp/files/CRMP/";

    private static final String HTML = "<!DOCTYPE html>\n" +
            "<html lang=\"ru\"><head><meta charset=\"UTF-8\">\n" +
            "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0,user-scalable=no\">\n" +
            "<title>GreenTech Launcher</title><style>\n" +
            "*{box-sizing:border-box;margin:0;padding:0;font-family:'Segoe UI',Roboto,sans-serif}\n" +
            "body{background:#0b0f0c;color:#e0eee4;display:flex;justify-content:center;align-items:center;min-height:100vh;overflow:hidden}\n" +
            ".launcher{width:100%;max-width:820px;background:#111a14;border:1px solid #1f3325;border-radius:12px;padding:22px;position:relative}\n" +
            ".header{display:flex;align-items:center;gap:12px;margin-bottom:20px}\n" +
            ".logo{background:#2ecc71;color:#0b0f0c;font-weight:900;font-size:20px;padding:8px 12px;border-radius:8px}\n" +
            ".title{font-size:24px;font-weight:800;letter-spacing:1px}.title span{color:#2ecc71}\n" +
            ".subtitle{font-size:10px;color:#7a9482;letter-spacing:2px}\n" +
            ".grid{display:grid;grid-template-columns:1.15fr 1fr;gap:18px}\n" +
            ".card{background:#0d1410;border:1px solid #1c2e20;border-radius:8px;padding:15px}\n" +
            "h3{font-size:14px;color:#a8c4b2;margin-bottom:10px;font-weight:600}\n" +
            "label{font-size:11px;color:#6f8f7a;display:block;margin-bottom:4px;text-transform:uppercase}\n" +
            "input{width:100%;background:#131d16;border:1px solid #233b2b;color:#fff;padding:10px 12px;border-radius:6px;margin-bottom:10px}\n" +
            "input:focus{border-color:#2ecc71}\n" +
            ".btn-group{display:flex;gap:10px;margin-bottom:10px}\n" +
            "button{flex:1;padding:11px;border:none;border-radius:6px;font-weight:700;cursor:pointer;font-size:13px}\n" +
            "button:disabled{opacity:.4;cursor:not-allowed}\n" +
            ".btn-play{background:#2ecc71;color:#08100b}\n" +
            ".btn-settings{background:#1d2e22;color:#cde6d5;border:1px solid #2e4d38}\n" +
            ".status{font-size:12px;color:#9ab5a3;margin-top:6px;min-height:18px;line-height:1.4}\n" +
            ".server-item{display:flex;justify-content:space-between;align-items:center;padding:9px 0;border-bottom:1px solid #1a2e20}\n" +
            ".server-item:last-child{border-bottom:none}\n" +
            ".server-item.active .s-name{color:#2ecc71}\n" +
            ".s-name{font-size:13px;font-weight:600;color:#fff}\n" +
            ".s-online{font-size:11px;color:#7c9684;margin-top:2px}\n" +
            ".badge{font-size:10px;padding:4px 8px;border-radius:12px;background:#1d3525;color:#2ecc71}\n" +
            ".badge.off{background:#3a1e1e;color:#e07a7a}\n" +
            ".badge.wait{background:#2a2a1a;color:#c8c87a}\n" +
            ".footer{display:flex;justify-content:space-between;margin-top:16px;font-size:11px;color:#56705f}\n" +
            ".loading{position:absolute;inset:0;background:#080c09;display:none;flex-direction:column;justify-content:center;align-items:center;z-index:10;border-radius:12px}\n" +
            ".loading.show{display:flex}\n" +
            ".lt{font-size:24px;font-weight:900;color:#2ecc71;letter-spacing:1px;margin-bottom:6px}\n" +
            ".ls{font-size:12px;color:#8aa893;margin-bottom:16px}\n" +
            ".map{width:100%;max-width:600px;flex:1;min-height:200px;max-height:280px;position:relative;border-radius:8px;overflow:hidden}\n" +
            "svg{width:100%;height:100%}\n" +
            ".cr-land{fill:#14283a;stroke:#3a5670;stroke-width:1}\n" +
            ".cr-city{fill:#2a4a6a;stroke:#6aa8d0;stroke-width:.8;transition:fill .5s,stroke .5s}\n" +
            ".cr-city.done{fill:#2ecc71;stroke:#5af3c0}\n" +
            ".cr-city.active{fill:#3a9fd0;stroke:#c6f0ff}\n" +
            ".cr-city text{font-size:7px;fill:#a8d0f0;font-weight:700;text-anchor:middle;pointer-events:none}\n" +
            ".cr-city.done+.cr-label{fill:#07120b}\n" +
            ".cr-road{stroke:#3a5670;stroke-width:.7;fill:none;stroke-dasharray:3 2}\n" +
            ".cr-road.done{stroke:#5fbf8f;stroke-dasharray:none}\n" +
            ".cr-pin{fill:#e74c3c;filter:drop-shadow(0 0 6px #e74c3c);animation:pulse 1.3s infinite}\n" +
            "@keyframes pulse{0%,100%{opacity:1}50%{opacity:.45}}\n" +
            ".pbar{width:80%;height:8px;background:#16220b;border-radius:4px;overflow:hidden}\n" +
            ".pfill{height:100%;background:linear-gradient(90deg,#2ecc71,#7ae60);width:0;transition:width .2s linear}\n" +
            ".pmeta{width:80%;display:flex;justify-content:space-between;margin-top:8px;font-size:12px;color:#9bb8a4}\n" +
            ".flist{width:80%;margin-top:10px;font-size:11px;color:#7a9482}\n" +
            ".flist div{display:flex;justify-content:space-between;padding:3px 0}\n" +
            ".flist .done{color:#2ecc71}.flist .skip{color:#4a8a5e}.flist .err{color:#e07a7a}\n" +
            ".tip{margin-top:10px;font-size:12px;color:#5e7a68;text-align:center}\n" +
            ".modal{position:absolute;inset:0;background:rgba(0,0,0,.88);display:none;justify-content:center;align-items:center;z-index:20}\n" +
            ".modal.show{display:flex}\n" +
            ".mbox{background:#111a14;border:1px solid #2e4d38;padding:18px;border-radius:10px;width:88%;max-width:420px}\n" +
            "@media(max-width:640px){.grid{grid-template-columns:1fr}}\n" +
            "</style></head><body>\n" +
            "<div class=\"launcher\">\n" +
            "  <div class=\"header\"><div class=\"logo\">GT</div>\n" +
            "  <div><div class=\"title\"><span>GREEN</span>TECH</div><div class=\"subtitle\">MOBILE LAUNCHER</div></div>\n" +
            "  </div>\n" +
            "  <div class=\"grid\">\n" +
            "    <div class=\"card\"><h3>Вход в игру</h3>\n" +
            "      <label>Никнейм</label><input id=\"nick\" value=\"Dmitriy_Asylim\" maxlength=\"24\">\n" +
            "      <div class=\"btn-group\">\n" +
            "        <button class=\"btn-play\" id=\"playBtn\" onclick=\"start()\">ИГРАТЬ</button>\n" +
            "        <button class=\"btn-settings\" onclick=\"openCfg()\">НАСТРОЙКИ</button>\n" +
            "      </div>\n" +
            "      <div class=\"status\" id=\"status\">Проверка клиента...</div>\n" +
            "    </div>\n" +
            "    <div class=\"card\"><h3>Серверы Criminal Russia</h3><div id=\"srvList\"></div></div>\n" +
            "  </div>\n" +
            "  <div class=\"footer\"><span>GreenTech · Criminal Russia</span><span>онлайн</span><span>v7.1</span></div>\n" +
            "  <div class=\"loading\" id=\"loading\">\n" +
            "    <div class=\"lt\">CRIMINAL RUSSIA</div>\n" +
            "    <div class=\"ls\" id=\"lsub\">Подключение...</div>\n" +
            "    <div class=\"map\"><svg viewBox=\"0 0 600 400\" preserveAspectRatio=\"xMidYMid meet\">\n" +
            "      <defs><radialGradient id=\"sky\" cx=\"50%\" cy=\"40%\" r=\"70%\"><stop offset=\"0%\" stop-color=\"#122536\"/><stop offset=\"100%\" stop-color=\"#080c09\"/></radialGradient></defs>\n" +
            "      <rect width=\"600\" height=\"400\" fill=\"url(#sky)\"/>\n" +
            "      <path class=\"cr-land\" d=\"M60,140 L75,95 L120,70 L175,55 L240,48 L310,45 L380,52 L440,68 L495,90 L530,120 L545,160 L540,210 L520,255 L490,290 L450,315 L400,330 L345,338 L285,335 L225,325 L170,305 L125,275 L90,235 L65,190 Z\"/>\n" +
            "      <polygon class=\"cr-city\" id=\"r-north\" points=\"80,100 160,75 230,70 240,110 200,140 140,135 90,125\"/>\n" +
            "      <polygon class=\"cr-city\" id=\"r-ural\" points=\"240,80 330,85 360,140 340,195 280,200 235,165 220,115\"/>\n" +
            "      <polygon class=\"cr-city\" id=\"r-sib\" points=\"370,90 460,100 500,155 495,225 440,245 380,225 355,170\"/>\n" +
            "      <polygon class=\"cr-city\" id=\"r-south\" points=\"140,235 230,240 280,285 265,335 210,345 155,320 130,275\"/>\n" +
            "      <polygon class=\"cr-city\" id=\"r-spb\" points=\"90,120 140,115 155,155 130,180 95,175 80,150\"/>\n" +
            "      <text class=\"cr-label\" x=\"118\" y=\"152\">СПБ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-moscow\" points=\"160,175 215,170 235,205 210,235 170,230 150,205\"/>\n" +
            "      <text class=\"cr-label\" x=\"192\" y=\"208\">МОСКВА</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-nizhny\" points=\"255,205 305,210 315,245 285,270 250,265 235,235\"/>\n" +
            "      <text class=\"cr-label\" x=\"278\" y=\"242\">НИЖНИЙ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-kazan\" points=\"330,215 385,220 395,255 365,280 330,275 315,245\"/>\n" +
            "      <text class=\"cr-label\" x=\"355\" y=\"252\">КАЗАНЬ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-ekb\" points=\"410,230 470,235 480,275 450,300 410,295 395,265\"/>\n" +
            "      <text class=\"cr-label\" x=\"440\" y=\"268\">ЕКБ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-nsk\" points=\"490,270 535,275 540,315 515,335 485,330 475,300\"/>\n" +
            "      <text class=\"cr-label\" x=\"510\" y=\"308\">НОВОСИБ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-rostov\" points=\"140,285 195,290 210,325 180,345 140,345 125,315\"/>\n" +
            "      <text class=\"cr-label\" x=\"170\" y=\"318\">РОСТОВ</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-krasnodar\" points=\"215,300 270,305 280,340 250,360 215,355 200,330\"/>\n" +
            "      <text class=\"cr-label\" x=\"242\" y=\"333\">КРАСНОДАР</text>\n" +
            "      <polygon class=\"cr-city\" id=\"r-sochi\" points=\"285,330 335,335 345,365 320,380 290,375 275,355\"/>\n" +
            "      <text class=\"cr-label\" x=\"310\" y=\"358\">СОЧИ</text>\n" +
            "      <path class=\"cr-road\" id=\"rd1\" d=\"M118,152 Q155,178 192,208\"/>\n" +
            "      <path class=\"cr-road\" id=\"rd2\" d=\"M192,208 Q235,232 278,242 Q310,250 355,252\"/>\n" +
            "      <path class=\"cr-road\" id=\"rd3\" d=\"M355,252 Q400,265 440,268 Q475,290 510,308\"/>\n" +
            "      <path class=\"cr-road\" id=\"rd4\" d=\"M192,208 Q175,260 170,318 Q205,335 242,333 Q275,350 310,358\"/>\n" +
            "      <circle class=\"cr-pin\" id=\"pin\" cx=\"192\" cy=\"208\" r=\"5\" style=\"display:none\"/>\n" +
            "    </svg></div>\n" +
            "    <div class=\"pbar\"><div class=\"pfill\" id=\"pfill\"></div></div>\n" +
            "    <div class=\"pmeta\"><span id=\"pct\">0%</span><span id=\"pmeta\">0 МБ / 0 МБ</span></div>\n" +
            "    <div class=\"flist\" id=\"flist\"></div>\n" +
            "    <div class=\"tip\" id=\"tip\">Проверка...</div>\n" +
            "    <div style=\"margin-top:12px;width:80%\"><button class=\"btn-settings\" onclick=\"cancel()\" style=\"width:100%\">ОТМЕНА</button></div>\n" +
            "  </div>\n" +
            "  <div class=\"modal\" id=\"cfgModal\"><div class=\"mbox\">\n" +
            "    <h3 style=\"font-size:14px;color:#a8c4b2;margin-bottom:12px\">Настройки сервера</h3>\n" +
            "    <label>Название</label><input id=\"cName\" value=\"CR Online\">\n" +
            "    <label>IP адрес</label><input id=\"cIp\" value=\"185.169.134.3\">\n" +
            "    <label>Порт</label><input id=\"cPort\" type=\"number\" value=\"7777\">\n" +
            "    <div class=\"btn-group\" style=\"margin-top:8px\">\n" +
            "      <button class=\"btn-play\" onclick=\"saveCfg()\">СОХРАНИТЬ</button>\n" +
            "      <button class=\"btn-settings\" onclick=\"closeCfg()\">ОТМЕНА</button>\n" +
            "    </div>\n" +
            "  </div></div>\n" +
            "</div>\n" +
            "<script>\n" +
            "const FILES=[\n" +
            "  {n:'gtasa.apk', l:'GTA San Andreas APK', s:30000000, u:'https://ВАШ_ДОМЕН/files/gtasa.apk', t:'apk'},\n" +
            "  {n:'main.obb', l:'GTA SA OBB', s:1450000000, u:'https://ВАШ_ДОМЕН/files/main.obb', t:'obb'},\n" +
            "  {n:'crmp.apk', l:'CRMP Mobile клиент', s:25000000, u:'https://ВАШ_ДОМЕН/files/crmp.apk', t:'apk'},\n" +
            "  {n:'cr_map.zip', l:'Карта Criminal Russia', s:25000000, u:'https://ВАШ_ДОМЕН/files/cr_map.zip', t:'zip'}\n" +
            "];\n" +
            "let SERVERS=[\n" +
            "  {n:'CR Server #1', ip:'185.169.134.3', p:7777, on:null},\n" +
            "  {n:'CR Server #2', ip:'185.169.134.3', p:7777, on:null},\n" +
            "  {n:'CR Server #3', ip:'185.169.134.3', p:7777, on:null}\n" +
            "];\n" +
            "const CR_MAP_PATH='/storage/emulated/0/Android/data/com.example.crmp/files/CRMP/';\n" +
            "let selSrv=0,curIdx=0,totalSize=0,totalDone=0,lastBytes=0,lastTime=0,running=false;\n" +
            "let fStat=FILES.map(()=>'p');\n" +
            "const $=id=>document.getElementById(id);\n" +
            "const fmt=b=>b>=1e9?(b/1e9).toFixed(2)+' ГБ':b>=1e6?(b/1e6).toFixed(1)+' МБ':b>=1e3?(b/1e3).toFixed(0)+' КБ':b+' Б';\n" +
            "function renderSrv(){ $('srvList').innerHTML=SERVERS.map((s,i)=>`\n" +
            "  <div class=\"server-item ${i===selSrv?'active':''}\" onclick=\"pickSrv(${i})\"><div><div class=\"s-name\">${s.n}</div><div class=\"s-online\">${s.ip}:${s.p}</div></div><span class=\"badge ${s.on===null?'wait':(s.on>0?'':'off')}\">${s.on===null?'...':(s.on>0?s.on+' чел.':'офлайн')}</span></div>`).join(''); }\n" +
            "function pickSrv(i){ selSrv=i; renderSrv(); }\n" +
            "function pingAll(){ if(!window.AndroidLauncher||!AndroidLauncher.ping)return; SERVERS.forEach((s,i)=>{ s.on=null; AndroidLauncher.ping(s.ip,s.p,i); }); }\n" +
            "window.__pingCb=(idx,ms)=>{ if(SERVERS[idx]){ SERVERS[idx].on=ms>=0?SERVERS[idx].on:0; } renderSrv(); };\n" +
            "function openCfg(){ const s=SERVERS[selSrv]; $('cName').value=s.n; $('cIp').value=s.ip; $('cPort').value=s.p; $('cfgModal').classList.add('show'); }\n" +
            "function closeCfg(){ $('cfgModal').classList.remove('show'); }\n" +
            "function saveCfg(){ SERVERS[selSrv].n=$('cName').value||'Server'; SERVERS[selSrv].ip=$('cIp').value||'185.169.134.3'; SERVERS[selSrv].p=parseInt($('cPort').value)||7777; renderSrv(); closeCfg(); if(window.AndroidLauncher&&AndroidLauncher.saveServer) AndroidLauncher.saveServer(SERVERS[selSrv].ip,SERVERS[selSrv].p,SERVERS[selSrv].n); }\n" +
            "function updateMap(p){ const order=[['rd1',15],['rd2',30],['rd3',60],['rd4',80]]; for(const [r,at] of order){ const el=$(r); if(!el)continue; el.classList.remove('active'); if(p>=at)el.classList.add('done'); } }\n" +
            "window.__exRes={}; window.__exCb=(n,v)=>{ const r=window.__exRes[n]; if(r){ r(v); delete window.__exRes[n]; } };\n" +
            "window.__szRes={}; window.__szCb=(n,v)=>{ const r=window.__szRes[n]; if(r){ r(v); delete window.__szRes[n]; } };\n" +
            "const checkEx=n=>new Promise(r=>{ window.__exRes[n]=r; AndroidLauncher.fileExists(n); });\n" +
            "const checkSz=n=>new Promise(r=>{ window.__szRes[n]=r; AndroidLauncher.fileSize(n); });\n" +
            "let pending=null,rafScheduled=false;\n" +
            "function scheduleProgress(dl,tot){ pending=[dl,tot]; if(!rafScheduled){ rafScheduled=true; requestAnimationFrame(flush); } }\n" +
            "function flush(){ rafScheduled=false; if(!pending)return; const [dl,tot]=pending; pending=null; const now=performance.now(); const dt=now-lastTime; if(dt>200){ const sp=((dl-lastBytes)/dt)*1000; lastBytes=dl; lastTime=now; const pct=tot>0?Math.min(100,(dl/tot)*100):0; $('pfill').style.width=pct.toFixed(1)+'%'; $('pmeta').textContent=fmt(dl)+' / '+fmt(tot)+' · '+fmt(Math.max(0,sp))+'/с'; $('pct').textContent=Math.floor(pct)+'%'; $('flist').textContent=fmt(dl)+' / '+fmt(tot); } }\n" +
            "function flushByTotal(){ const pct=totalSize>0?(totalDone/totalSize)*100:0; $('pfill').style.width=Math.min(100,pct).toFixed(1)+'%'; $('pmeta').textContent=fmt(totalDone)+' / '+fmt(totalSize); $('pct').textContent=Math.floor(pct)+'%'; }\n" +
            "async function start(){ const nick=$('nick').value.trim(); if(nick.length<3){ alert('Ник минимум 3 символа'); return; } if(running)return; running=true; $('playBtn').disabled=true; totalSize=FILES.reduce((a,f)=>a+f.s,0); totalDone=0; curIdx=0; fStat=FILES.map(()=>'p'); const s=SERVERS[selSrv]; $('tip').textContent='Сервер: '+s.n+' ('+s.ip+':'+s.p+')'; renderSrv(); $('loading').classList.add('show'); await checkEx(); for(let i=0;i<FILES.length;i++){ if(fStat[i]==='ok'){ totalDone+=FILES[i].s; curIdx=i+1; } else { curIdx=i; break; } } if(curIdx>=FILES.length){ totalDone=totalSize; flushByTotal(); $('tip').textContent='Всё готово. Установка...'; await install(); return; } downloadNext(); }\n" +
            "function renderF2(){ $('flist').innerHTML=FILES.map((f,i)=>{ const st=fStat[i]; const cls=st==='ok'||st==='sk'?'done':(st==='err'?'err':''); return `<div class=\"${cls}\"><span>${f.l}</span><span>${st==='ok'?'✓':st==='sk'?'пропуск':st==='d'?'качается':st==='err'?'ошибка':'ожидание'}</span></div>`; }).join(''); }\n" +
            "function downloadNext(){ if(!running)return; while(curIdx<FILES.length&&fStat[curIdx]!=='p'){ if(fStat[curIdx]==='ok'){ curIdx++; } else break; } if(curIdx>=FILES.length){ totalDone=totalSize; flushByTotal(); $('tip').textContent='Всё готово. Установка...'; install(); return; } const f=FILES[curIdx]; fStat[curIdx]='d'; $('tip').textContent='Загрузка: '+f.l; renderF2(); lastBytes=0; lastTime=performance.now(); AndroidLauncher.startDownload(f.u,f.n); }\n" +
            "window.onDownloadProgress=(dl,tot)=>scheduleProgress(dl,tot);\n" +
            "window.onDownloadComplete=(name,path)=>{ const f=FILES[curIdx]; if(!f)return; f.path=path; fStat[curIdx]='ok'; totalDone+=f.s; curIdx++; flushByTotal(); renderF2(); downloadNext(); };\n" +
            "window.onDownloadError=(msg)=>{ $('tip').textContent='Ошибка: '+msg; running=false; $('playBtn').disabled=false; $('loading').classList.remove('show'); };\n" +
            "async function install(){ for(const f of FILES){ if(!f.path){ f.path=AndroidLauncher.getPath(f.n); } if(f.t==='apk'){ $('tip').textContent='Установка '+f.l+'...'; AndroidLauncher.installApk(f.path); await new Promise(r=>setTimeout(r,3500)); } else if(f.t==='obb'){ $('tip').textContent='Установка OBB...'; AndroidLauncher.moveObb(f.path); await new Promise(r=>setTimeout(r,1500)); } else if(f.t==='zip'){ $('tip').textContent='Распаковка карты CR...'; AndroidLauncher.unzipTo(f.path,CR_MAP_PATH); await new Promise(r=>setTimeout(r,2000)); } } $('tip').textContent='Готово!'; running=false; $('playBtn').disabled=false; $('loading').classList.remove('show'); }\n" +
            "function launch(){ const nick=$('nick').value.trim(); const s=SERVERS[selSrv]; $('tip').textContent='Запуск игры...'; AndroidLauncher.launchGame(nick,s.ip,s.p); }\n" +
            "function cancel(){ running=false; if(window.AndroidLauncher) AndroidLauncher.cancelDownload(); $('loading').classList.remove('show'); $('playBtn').disabled=false; }\n" +
            "window.__clientCb=(v)=>{ if(window.__clientCheck){ const r=window.__clientCheck; window.__clientCheck=null; r(v); } };\n" +
            "async function checkClient(){ if(!window.AndroidLauncher)return; AndroidLauncher.checkInstalledGame(); const installed=await new Promise(r=>{ window.__clientCheck=r; setTimeout(()=>{ if(window.__clientCheck===r){ window.__clientCheck=null; r(false); } },1500); }); if(installed){ $('status').textContent='Клиент установлен'; $('playBtn').onclick=launch; } else { $('status').textContent='Клиент не найден. Установите APK при первом запуске.'; } }\n" +
            "renderSrv(); setTimeout(checkClient,400); setTimeout(pingAll,1000);\n" +
            "</script></body></html>";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new Bridge(), "AndroidLauncher");
        webView.loadDataWithBaseURL("file:///android_asset/", HTML, "text/html", "UTF-8", null);

        dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);

        requestAppPermissions();
    }

    private void requestAppPermissions() {
        // 1. Доступ ко всем файлам на Android 11+ (для Android/obb и Android/data)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    i.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(i);
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // 2. Память на Android 10 и ниже
            requestPermissions(new String[]{
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            }, 1);
        }

        // 3. Разрешение на установку APK (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !getPackageManager().canRequestPackageInstalls()) {
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception ignored) {}
        }
    }

    private File dir() {
        File d = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "CR_Launcher");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    class Bridge {

        @JavascriptInterface
        public void fileExists(String name) {
            File f = new File(dir(), name);
            boolean ex = f.exists();
            handler.post(() -> webView.evaluateJavascript(
                    "window.__exCb && window.__exCb('" + name + "', " + ex + ")", null));
        }

        @JavascriptInterface
        public void fileSize(String name) {
            File f = new File(dir(), name);
            long sz = f.exists() ? f.length() : 0;
            handler.post(() -> webView.evaluateJavascript(
                    "window.__szCb && window.__szCb('" + name + "', " + sz + ")", null));
        }

        @JavascriptInterface
        public String getPath(String name) {
            return new File(dir(), name).getAbsolutePath();
        }

        @JavascriptInterface
        public void startDownload(String url, String name) {
            handler.post(() -> doDownload(url, name));
        }

        @JavascriptInterface
        public void cancelDownload() {
            handler.post(() -> {
                if (currentId != -1) {
                    dm.remove(currentId);
                    currentId = -1;
                }
            });
        }

        @JavascriptInterface
        public void installApk(String path) {
            handler.post(() -> installApkImpl(path));
        }

        @JavascriptInterface
        public void moveObb(String path) {
            handler.post(() -> moveObbImpl(path));
        }

        @JavascriptInterface
        public void unzipTo(String zipPath, String targetDir) {
            handler.post(() -> unzipImpl(zipPath, targetDir));
        }

        @JavascriptInterface
        public void checkInstalledGame() {
            boolean found = false;
            for (String p : GAME_PKGS) {
                try {
                    getPackageManager().getPackageInfo(p, 0);
                    found = true;
                    break;
                } catch (PackageManager.NameNotFoundException ignored) {}
            }
            final boolean f = found;
            handler.post(() -> webView.evaluateJavascript(
                    "window.__clientCb && window.__clientCb(" + f + ")", null));
        }

        @JavascriptInterface
        public void ping(final String ip, final int port, final int idx) {
            new Thread(() -> {
                int ms = -1;
                try (Socket s = new Socket()) {
                    long t = System.currentTimeMillis();
                    s.connect(new InetSocketAddress(ip, port), 2500);
                    ms = (int) (System.currentTimeMillis() - t);
                } catch (Exception e) {
                    ms = -1;
                }
                final int f = ms;
                handler.post(() -> webView.evaluateJavascript(
                        "window.__pingCb && window.__pingCb(" + idx + ", " + f + ")", null));
            }).start();
        }

        @JavascriptInterface
        public void saveServer(String ip, int port, String name) {
            getSharedPreferences("gt_cfg", MODE_PRIVATE).edit()
                    .putString("server_ip", ip)
                    .putInt("server_port", port)
                    .putString("server_name", name)
                    .apply();
        }

        @JavascriptInterface
        public void launchGame(String nick, String ip, int port) {
            handler.post(() -> launchImpl(nick, ip, port));
        }
    }

    private void doDownload(String url, String name) {
        currentFile = name;
        currentOut = new File(dir(), name);
        if (currentOut.exists()) currentOut.delete();

        DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
        r.setTitle(name);
        r.setDescription("Загрузка " + name);
        r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
        r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "CR_Launcher/" + name);
        r.setAllowedOverMetered(true);
        r.setAllowedOverRoaming(true);

        try {
            currentId = dm.enqueue(r);
            poll();
        } catch (Exception e) {
            toast("Ошибка старта загрузки: " + e.getMessage());
            webView.post(() -> webView.evaluateJavascript(
                    "window.onDownloadError && window.onDownloadError('" + e.getMessage() + "')", null));
        }
    }

    private void poll() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (currentId == -1) return;
                DownloadManager.Query q = new DownloadManager.Query().setFilterById(currentId);
                Cursor c = dm.query(q);
                if (c != null && c.moveToFirst()) {
                    int st = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
                    long dl = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    long tot = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    webView.evaluateJavascript(
                            "window.onDownloadProgress && window.onDownloadProgress(" + dl + "," + Math.max(tot, 1) + ")", null);

                    if (st == DownloadManager.STATUS_SUCCESSFUL) {
                        currentId = -1;
                        String p = currentOut.getAbsolutePath().replace("\\", "\\\\");
                        webView.evaluateJavascript(
                                "window.onDownloadComplete && window.onDownloadComplete('" + currentFile + "','" + p + "')", null);
                        c.close();
                        return;
                    } else if (st == DownloadManager.STATUS_FAILED) {
                        currentId = -1;
                        webView.evaluateJavascript(
                                "window.onDownloadError && window.onDownloadError('Ошибка загрузки')", null);
                        c.close();
                        return;
                    }
                }
                if (c != null) c.close();
                handler.postDelayed(this, 300);
            }
        }, 300);
    }

    private void installApkImpl(String path) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !getPackageManager().canRequestPackageInstalls()) {
            toast("Разрешите установку неизвестных приложений");
            Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }

        File f = new File(path);
        if (!f.exists()) {
            toast("APK не найден: " + path);
            return;
        }

        try {
            Uri uri = FileProvider.getUriForFile(this, FILE_PROVIDER_AUTH, f);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(i);
        } catch (Exception e) {
            toast("Ошибка установки: " + e.getMessage());
        }
    }

    private void moveObbImpl(String srcPath) {
        File src = new File(srcPath);
        File dst = new File(OBB_DEST);
        if (dst.getParentFile() != null) dst.getParentFile().mkdirs();
        try {
            copyFile(src, dst);
            toast("OBB установлен");
        } catch (IOException e) {
            toast("OBB: " + e.getMessage());
        }
    }

    private void copyFile(File src, File dst) throws IOException {
        try (InputStream in = new FileInputStream(src);
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
        }
    }

    private void unzipImpl(String zipPath, String targetDir) {
        File zipFile = new File(zipPath);
        File outDir = new File(targetDir);
        if (!outDir.exists()) outDir.mkdirs();

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                File out = new File(outDir, entry.getName());
                if (entry.isDirectory()) {
                    out.mkdirs();
                    continue;
                }
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    int len;
                    while ((len = zis.read(buf)) > 0) {
                        fos.write(buf, 0, len);
                    }
                }
            }
            toast("Карта CR установлена");
        } catch (Exception e) {
            toast("Ошибка распаковки: " + e.getMessage());
        }
    }

    private void launchImpl(String nick, String ip, int port) {
        getSharedPreferences("gt_cfg", MODE_PRIVATE).edit()
                .putString("nick", nick)
                .putString("server", ip + ":" + port)
                .putString("server_ip", ip)
                .putInt("server_port", port)
                .apply();

        String target = null;
        for (String p : GAME_PKGS) {
            try {
                getPackageManager().getPackageInfo(p, 0);
                target = p;
                break;
            } catch (PackageManager.NameNotFoundException ignored) {}
        }

        if (target == null) {
            toast("Клиент игры не установлен");
            return;
        }

        Intent i = getPackageManager().getLaunchIntentForPackage(target);
        if (i == null) {
            toast("Не удалось запустить " + target);
            return;
        }

        i.putExtra("nick", nick);
        i.putExtra("server_ip", ip);
        i.putExtra("server_port", port);
        i.putExtra("server", ip + ":" + port);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        try {
            startActivity(i);
            toast("Запуск " + target);
        } catch (Exception e) {
            toast("Ошибка: " + e.getMessage());
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
