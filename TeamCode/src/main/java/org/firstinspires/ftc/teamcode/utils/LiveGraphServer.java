package org.firstinspires.ftc.teamcode.utils;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import fi.iki.elonen.NanoHTTPD;

public class LiveGraphServer extends NanoHTTPD {
    private static final int MAX_SAMPLES = 1000;

    private final Map<String, ArrayDeque<double[]>> series = new LinkedHashMap<>();
    private final long startTime = System.currentTimeMillis();

    public LiveGraphServer(int port) {
        super(port);
    }

    /**
     * Call from your OpMode loop. Each unique name gets its own line.
     */
    public void put(String name, double value) {
        double t = System.currentTimeMillis() - startTime;
        synchronized (series) {
            ArrayDeque<double[]> q = series.get(name);
            if (q == null) {
                q = new ArrayDeque<>();
                series.put(name, q);
            }
            q.addLast(new double[]{t, value});
            while (q.size() > MAX_SAMPLES) q.removeFirst();
        }
    }

    /**
     * Wipe all data (e.g. at the start of a test run).
     */
    public void clear() {
        synchronized (series) {
            series.clear();
        }
    }

    @Override
    public Response serve(IHTTPSession session) {
        if (session.getUri().equals("/data")) {
            Response r = newFixedLengthResponse(Response.Status.OK, "application/json", buildJson());
            r.addHeader("Cache-Control", "no-store");
            return r;
        }
        return newFixedLengthResponse(Response.Status.OK, "text/html", HTML);
    }

    private String buildJson() {
        StringBuilder sb = new StringBuilder("{");
        synchronized (series) {
            boolean firstSeries = true;
            for (Map.Entry<String, ArrayDeque<double[]>> e : series.entrySet()) {
                if (!firstSeries) sb.append(',');
                firstSeries = false;
                String safe = e.getKey().replace("\\", "\\\\").replace("\"", "\\\"");
                sb.append('"').append(safe).append("\":[");
                boolean first = true;
                for (double[] s : e.getValue()) {
                    if (!first) sb.append(',');
                    first = false;
                    sb.append(String.format(Locale.US, "[%.0f,%.4f]", s[0], s[1]));
                }
                sb.append(']');
            }
        }
        return sb.append('}').toString();
    }

    private static final String HTML =
            "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>" +
                    "<style>" +
                    "body{margin:0;background:#111;color:#eee;font-family:sans-serif}" +
                    "#tabs{display:flex;overflow-x:auto;background:#1a1a1a}" +
                    ".tab{background:#222;color:#eee;border:0;padding:10px 16px;font-size:16px;white-space:nowrap;cursor:pointer}" +
                    ".tab.active{background:#4af;color:#000;font-weight:bold}" +
                    "#readout{padding:8px;font-size:22px;display:flex;gap:20px;flex-wrap:wrap}" +
                    "canvas{width:100vw;height:78vh;display:block}" +
                    "</style></head><body>" +
                    "<div id='tabs'></div><div id='readout'>waiting for data...</div><canvas id='c'></canvas><script>" +
                    "const c=document.getElementById('c'),ctx=c.getContext('2d')," +
                    " bar=document.getElementById('tabs'),rd=document.getElementById('readout');" +
                    "const COLORS=['#4af','#fa4','#4f8','#f55','#c8f','#ff4','#4ff','#f8c'];" +
                    "let selected=null,lastKey=null,data={};" +   // selected === null means the "All" tab

                    "function styleTabs(){" +
                    " for(const b of bar.children){" +
                    "  b.className='tab'+(b.dataset.name===(selected===null?'':selected)?' active':'');}}" +

                    "function buildTabs(names){" +
                    " const key=names.join('|');" +
                    " if(key===lastKey)return;lastKey=key;" +      // only rebuild when the set of names changes
                    " bar.innerHTML='';" +
                    " const add=(label,value)=>{" +
                    "  const b=document.createElement('button');" +
                    "  b.textContent=label;b.dataset.name=value===null?'':value;" +
                    "  b.onclick=()=>{selected=value;styleTabs();draw();};" +
                    "  bar.appendChild(b);};" +
                    " add('All',null);" +
                    " names.forEach(n=>add(n,n));" +
                    " styleTabs();}" +

                    "function draw(){" +
                    " const names=Object.keys(data);" +
                    " const shown=(selected!==null&&data[selected])?[selected]:names;" +
                    " c.width=c.clientWidth;c.height=c.clientHeight;ctx.clearRect(0,0,c.width,c.height);" +
                    " let min=Infinity,max=-Infinity,t0=Infinity,t1=-Infinity;" +
                    " for(const n of shown){for(const p of data[n]){" +
                    "  min=Math.min(min,p[1]);max=Math.max(max,p[1]);t0=Math.min(t0,p[0]);t1=Math.max(t1,p[0]);}}" +
                    " if(!isFinite(min)||t0===t1)return;" +
                    " if(min===max){min-=1;max+=1;}" +
                    " const pad=(max-min)*0.1;min-=pad;max+=pad;" +
                    " const L=55,B=10;" +
                    " const X=t=>L+(t-t0)/(t1-t0)*(c.width-L-10);" +
                    " const Y=y=>c.height-B-(y-min)/(max-min)*(c.height-B-10);" +
                    " ctx.strokeStyle='#333';ctx.fillStyle='#aaa';ctx.font='12px sans-serif';ctx.lineWidth=1;" +
                    " for(let i=0;i<=4;i++){const y=min+(max-min)*i/4;ctx.beginPath();" +
                    "  ctx.moveTo(L,Y(y));ctx.lineTo(c.width,Y(y));ctx.stroke();ctx.fillText(y.toFixed(2),2,Y(y)+4);}" +
                    " let html='';" +
                    " for(const n of shown){" +
                    "  const col=COLORS[names.indexOf(n)%COLORS.length],d=data[n];" +   // color stays the same on every tab
                    "  ctx.strokeStyle=col;ctx.lineWidth=2;ctx.beginPath();" +
                    "  d.forEach((p,i)=>i?ctx.lineTo(X(p[0]),Y(p[1])):ctx.moveTo(X(p[0]),Y(p[1])));ctx.stroke();" +
                    "  if(d.length)html+='<span style=\"color:'+col+'\">'+n+': '+d[d.length-1][1].toFixed(3)+'</span>';}" +
                    " rd.innerHTML=html;}" +

                    "async function tick(){try{" +
                    " const r=await fetch('/data');data=await r.json();" +
                    " buildTabs(Object.keys(data));draw();" +
                    "}catch(e){}}" +
                    "setInterval(tick,100);tick();" +
                    "</script></body></html>";
}