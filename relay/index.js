let init
const page=`<!doctype html><meta name="viewport" content="width=device-width,initial-scale=1"><title>LAN Shooter • Room service</title>
<style>body{background:#081829;color:#edf8ff;font:17px/1.55 system-ui;margin:10vh auto;padding:5vw;max-width:550px}h1{font:bold italic clamp(44px,10vw,76px)/.96 system-ui;letter-spacing:-3px;margin:28px 0}b,output{color:#61f2c4}button{background:#61f2c4;border:none;padding:16px 24px;border-radius:12px;font:bold 16px system-ui;color:#081829;cursor:pointer}output{display:block;margin:18px 0}p{color:#bfd1df}</style>
<b>LAN SHOOTER &nbsp; / &nbsp; 4.8</b><h1>PRIVATE ROOMS</h1><p>Open the Android game and tap Create room. Share the four-digit code with up to seven friends. Chat in the lobby, then have the host tap Start match. Keep the host phone in the game.</p>
<button id="check">Test two connections</button><output id="result"></output>
<script>
check.onclick=async()=>{
 check.disabled=true;result.textContent='Connecting…'
 async function call(op,...args){let r=await fetch('/v48',{method:'POST',body:[op,...args].join('|')});let t=await r.text();if(!r.ok||t.startsWith('!'))throw Error('Unavailable');return t}
 try{
 let [code,token]=(await call('create')).split('|'), guest=(await call('join',code)).split('|')[0]
 const input=btoa('x'.repeat(34)),frame=btoa('y'.repeat(200))
 await call('start',code,token)
 await call('input',code,guest,input)
 let a=await call('frame',code,token,frame)
 let b=await call('input',code,guest,input)
 await call('leave',code,token)
 result.textContent=a.includes(input)&&b===frame?'Passed • Both connections exchanged data and the test room closed.':'Please retry.'
 }catch(e){result.textContent='Connection failed. Please retry.'}finally{check.disabled=false}
}
</script>`
const id=()=>crypto.randomUUID().replaceAll('-','')
const send=t=>new Response(t,{headers:{'cache-control':'no-store'}})
export default {async fetch(req,env){
 const path=new URL(req.url).pathname
 if(path==='/v42'||path==='/v48')return lobby(req,env.DB,path==='/v48')
 if(path==='/')return new Response(page,{headers:{'content-type':'text/html; charset=utf-8'}})
 if(path!='/room'||req.method!=='POST')return new Response('Missing',{status:404})
 if(+req.headers.get('content-length')>6000)return send('!Size')
 const [op,c,k,data='']=(await req.text()).split('|')
 const db=env.DB, q=(s,...v)=>v.length?db.prepare(s).bind(...v):db.prepare(s)
 init??=db.batch([q('CREATE TABLE IF NOT EXISTS players (room TEXT, token TEXT PRIMARY KEY, slot INTEGER, stamp INTEGER, val TEXT, UNIQUE(room,slot))'),q('CREATE INDEX IF NOT EXISTS expiry ON players(stamp)')]).catch(e=>{init=null;throw e})
 await init
 const now=Date.now(),cut=now-30000
 if(op==='create'){
 let code=id().slice(0,8).toUpperCase(),token=id()
 await db.batch([q('DELETE FROM players WHERE stamp < ?',cut),q("INSERT INTO players VALUES (?,?,0,?,'')",code,token,now)])
 return send(code+'|'+token)
 }
 if(!/^[A-F0-9]{8}$/.test(c))return send('!Check room code')
 if(op==='join'){
 let token=id()
 let [,host,add]=await db.batch([q('DELETE FROM players WHERE room=? AND stamp<?',c,cut),q('SELECT slot FROM players WHERE room=? AND slot=0',c),q("INSERT INTO players SELECT ?,?,value,?,'' FROM json_each('[1,2,3,4,5,6,7]') WHERE value NOT IN (SELECT slot FROM players WHERE room=?) AND EXISTS(SELECT 1 FROM players WHERE room=? AND slot=0) ORDER BY value LIMIT 1 RETURNING slot",c,token,now,c,c)])
 return send(!host.results.length?'!Room not found':add.results.length?token+'|'+add.results[0].slot:'!Room full')
 }
 if(!/^[a-f0-9]{32}$/.test(k))return send('!Invalid session')
 if(op==='leave'){
 await q('DELETE FROM players WHERE room=? AND (token=? OR EXISTS(SELECT 1 FROM players WHERE room=? AND token=? AND slot=0))',c,k,c,k).run()
 return send('OK')
 }
 const host=op==='frame'
 if((!host&&op!=='input')||!data.match(/^[A-Za-z0-9+/]+={0,2}$/)|| (host?data.length>5464:data.length!==48))return send('!Bad packet')
 let [update,read]=await db.batch([q('UPDATE players SET val=?,stamp=? WHERE room=? AND token=? AND stamp>=? AND slot'+(host?'=0':'>0'),data,now,c,k,cut),q('SELECT slot,val FROM players WHERE room=? AND stamp>=? AND slot'+(host?'>0':'=0'),c,host?now-5500:cut)])
 if(!update.meta.changes||(!host&&!read.results.length))return send('!Room closed')
 return send(host?read.results.filter(r=>r.val).map(r=>r.slot+':'+r.val).join(','):read.results[0].val)
}}
let ready
async function lobby(req,db,short){
 if(req.method!=='POST'||+req.headers.get('content-length')>6000)return send('!Invalid request')
 const [op,c,k,d='',nonce='']=(await req.text()).split('|')
 const q=(s,...v)=>v.length?db.prepare(s).bind(...v):db.prepare(s)
 ready??=db.batch([
 q("CREATE TABLE IF NOT EXISTS seats(room TEXT,slot INTEGER,token TEXT PRIMARY KEY,nick TEXT,stamp INTEGER,started INTEGER DEFAULT 0,val TEXT DEFAULT '',UNIQUE(room,slot))"),
 q("CREATE INDEX IF NOT EXISTS stale ON seats(stamp)"),
 q("CREATE TABLE IF NOT EXISTS lines(seq INTEGER PRIMARY KEY,room TEXT,slot INTEGER,nick TEXT,msg TEXT,nonce TEXT,stamp INTEGER,UNIQUE(room,nonce))")
 ]).catch(e=>{ready=null;throw e})
 await ready
 const now=Date.now(),cut=now-300000
 const generate=()=>short?String(1000+crypto.getRandomValues(new Uint32Array(1))[0]%9000):id().slice(0,8).toUpperCase()
 if(op!=='create'&&!(short?/^[0-9]{4}$/:/^[A-F0-9]{8}$/).test(c))return send('!Check room code')
 const owner="SELECT started FROM seats WHERE room=? AND slot=0 AND stamp>=?"
 if(op==='create'||op==='join'){
  const token=id(),nick=d.replace(/[^A-Za-z0-9_ ]/g,'').trim().slice(0,10)||'Pilot'
  if(op==='create'){
   await db.batch([q('DELETE FROM seats WHERE stamp<?',cut),q('DELETE FROM lines WHERE NOT EXISTS(SELECT 1 FROM seats WHERE seats.room=lines.room AND slot=0)')])
   for(let attempt=0;attempt<12;attempt++){
    const code=generate()
    const r=await q('INSERT OR IGNORE INTO seats(room,slot,token,nick,stamp) SELECT ?,0,?,?,? WHERE NOT EXISTS(SELECT 1 FROM seats WHERE room=?)',code,token,nick,now,code).run()
    if(r.meta.changes)return send(code+'|'+token)
   }
   return send('!Rooms busy. Please try again.')
  }
  let [,h,a]=await db.batch([q('DELETE FROM seats WHERE room=? AND stamp<?',c,cut),q(owner,c,cut),
   q("INSERT INTO seats(room,slot,token,nick,stamp) SELECT ?,value,?,?,? FROM json_each('[1,2,3,4,5,6,7]') WHERE value NOT IN (SELECT slot FROM seats WHERE room=?) AND ("+owner+")=0 ORDER BY value LIMIT 1 RETURNING slot",c,token,nick,now,c,c,cut)])
  if(!h.results.length)return send('!Room not found')
  return send(h.results[0].started?'!Match already started':a.results.length?token+'|'+a.results[0].slot:'!Room full')
 }
 if(!/^[a-f0-9]{32}$/.test(k))return send('!Invalid session')
 const hostKey='EXISTS(SELECT 1 FROM seats WHERE room=? AND token=? AND slot=0)'
 if(op==='leave'){
  await db.batch([q('DELETE FROM lines WHERE room=? AND '+hostKey,c,c,k),q('DELETE FROM seats WHERE room=? AND (token=? OR '+hostKey+')',c,k,c,k)])
  return send('OK')
 }
 if(op==='poll'||op==='start'||op==='say'){
  let work=[q('UPDATE seats SET stamp=? WHERE room=? AND token=? AND stamp>=? RETURNING slot',now,c,k,cut)]
  if(op==='start')work.push(q('UPDATE seats SET started=1 WHERE room=? AND token=? AND slot=0 AND stamp>=? AND EXISTS(SELECT 1 FROM seats WHERE room=? AND slot>0 AND stamp>=?)',c,k,cut,c,now-30000))
  if(op==='say'){
   if(!/^[a-zA-Z0-9+/]{1,480}={0,2}$/.test(d)||!/^[a-f0-9]{32}$/.test(nonce))return send('!Invalid message')
   work.push(q('INSERT OR IGNORE INTO lines(room,slot,nick,msg,nonce,stamp) SELECT room,slot,nick,?,?,? FROM seats WHERE room=? AND token=? AND stamp>=? AND ('+owner+')=0',d,nonce,now,c,k,cut,c,cut),q('DELETE FROM lines WHERE room=? AND seq NOT IN (SELECT seq FROM lines WHERE room=? ORDER BY seq DESC LIMIT 24)',c,c))
  }
  work.push(q('SELECT slot,nick,started FROM seats WHERE room=? AND stamp>=? ORDER BY slot',c,cut),q('SELECT slot,nick,msg FROM lines WHERE room=? ORDER BY seq',c))
  let result=await db.batch(work),msgs=result.pop().results,list=result.pop().results
  if(!result[0].results.length||list[0]?.slot!==0)return send('!Room closed')
  if(op==='start'&&result[0].results[0].slot!==0)return send('!Host only')
  if(list[0].started)return send('GO')
  return send(['WAIT',list.map(x=>x.slot+':'+x.nick).join(','),...msgs.map(x=>x.slot+':'+x.nick+':'+x.msg)].join('|'))
 }
 if(op==='restore'){
  const seat=await q('SELECT val FROM seats WHERE room=? AND token=? AND slot=0 AND stamp>=?',c,k,cut).first()
  return send(seat?seat.val.split('~').pop():'!Room closed')
 }
 const host=op==='frame', fast=/^[0-9]{18}$/.test(nonce)
 if((!host&&op!=='input')||!d.match(/^[A-Za-z0-9+/]+={0,2}$/)||(host?d.length>5464:d.length!==48))return send('!Bad packet')
 // Discard superseded uploads when requests finish out of order.
 const save=fast?"CASE WHEN substr(val,19,1)='~' AND substr(val,1,18)>? THEN val ELSE ? END":"?"
 const values=fast?[nonce,nonce+'~'+d]:[d]
 let [u,r]=await db.batch([q('UPDATE seats SET val='+save+',stamp=max(stamp,?) WHERE room=? AND token=? AND stamp>=? AND slot'+(host?'=0':'>0')+' AND ('+owner+')=1',...values,now,c,k,cut,c,cut),q('SELECT slot,val,stamp FROM seats WHERE room=? AND stamp>=? AND slot'+(host?'>0':'=0'),c,host&&!fast?now-8000:cut)])
 if(!u.meta.changes||(!host&&!r.results.length))return send('!Room closed')
 const val=x=>x.val.split('~').pop()
 if(host)return send(r.results.filter(x=>x.val).map(x=>x.slot+':'+(fast&&now-x.stamp>2500?'idle':val(x))).join(','))
 const x=r.results[0]
 return send(fast&&now-x.stamp>5000?'PAUSE':val(x))
}
