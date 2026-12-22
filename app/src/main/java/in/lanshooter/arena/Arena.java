package in.lanshooter.arena;
import android.app.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import static java.lang.Math.*;
public class Arena extends Activity {
 Board board;
 public void onCreate(Bundle b){super.onCreate(b);board=new Board();setContentView(board);recover();getWindow().addFlags(128);}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static Match active;
 void remember(){
 Match m=board.g;
 if(m==null||!m.online||!m.live||m.key.isEmpty())return;
 board.prefs.edit().putString("session",m.room+"|"+m.key+"|"+m.slot+"|"+m.mode)
 .putLong("saved",System.currentTimeMillis()).apply();
 }
 void recover(){
 if(active!=null&&active.live){board.g=active;return;}
 String[] a=board.prefs.getString("session","").split("[|]");
 long age=System.currentTimeMillis()-board.prefs.getLong("saved",0);
 if(a.length!=4||age<0||age>300000L||!a[0].matches("[0-9]{4}")||!a[1].matches("[a-f0-9]{32}"))return;
 Match m=new Match(Integer.parseInt(a[3]),"");
 m.loot=board.loot;m.setup(board.level,board.game,board.limit,board.bots,board.nick);
 m.room=a[0];m.key=a[1];m.slot=Integer.parseInt(a[2]);m.restoring=true;
 m.status="Resuming room…";board.g=active=m;m.start();
 }
 public void onBackPressed(){
 if(board.g!=null)board.leavePrompt();
 else if(board.page!=0){board.page=0;board.invalidate();}else board.exitPrompt();
 }
 protected void onDestroy(){
 if(board.g==null||!board.g.online)board.stop();
 else if(board.chatBox!=null)board.chatBox.dismiss();
 if(board.audio!=null)board.audio.release();super.onDestroy();
 }
 protected void onPause(){board.release();if(board.g!=null)board.g.pauseSolo(1,true);remember();super.onPause();}
 protected void onResume(){super.onResume();if(board.g!=null)board.g.pauseSolo(1,false);board.follow=false;board.invalidate();}
 class Board extends View{
 Match g;Canvas c;Paint pen=new Paint(3);int L=-1,R=-1;float scale=1,ox,oy,lx,ly,rx,ry;
 int white=0xfff5faff,green=0xff56efc4,orange=0xffff8752,ink=0xff091725;
 int[] colors={green,orange,0xffffdc60,0xffa0aaff,0xffff75bf,0xff62cdff,0xffc8fd67,white};

 int soloRule,level,game,limit=10,bots=2;String nick="Pilot";boolean stats,sound=true;
 android.content.SharedPreferences prefs;
 android.media.SoundPool audio;int[] fx=new int[4];int heardShots,prevShot,prevHP,prevWins,prevBoom;
 boolean loot=true;
 void init(){
 for(int w=0;w<sprites.length;w++){
 int res=getResources().getIdentifier("weapon"+w,"raw",getPackageName());
 sprites[w]=BitmapFactory.decodeResource(getResources(),res);
 }
 prefs=getSharedPreferences("pilot",0);loot=prefs.getBoolean("loot",true);nick=prefs.getString("name","Pilot");sound=prefs.getBoolean("sound",true);
 soloRule=prefs.getInt("soloRule",0);level=prefs.getInt("level",0);game=prefs.getInt("game",0);limit=prefs.getInt("limit",10);bots=prefs.getInt("bots",2);
 try{audio=new android.media.SoundPool(6,3,0);for(int i=0;i<4;i++)fx[i]=audio.load(Arena.this,getResources().getIdentifier("fx"+i,"raw",getPackageName()),1);}catch(Exception ignored){}
 }
 void effect(int i,float rate){if(audio!=null&&sound&&hasWindowFocus())audio.play(fx[i],.55f,.55f,1,0,rate);}
 void save(){prefs.edit().putInt("soloRule",soloRule).putBoolean("loot",loot).putString("name",nick).putBoolean("sound",sound).putInt("level",level).putInt("game",game).putInt("limit",limit).putInt("bots",bots).apply();}
 void tile(float x,float y,float w,float h,int color){pen.setColor(color);c.drawRoundRect(new RectF(x,y,x+w,y+h),12,12,pen);}
 int page=0;
 final int mist=0xffadc1d0;
 final Typeface titleFont=Typeface.create("sans-serif-black",Typeface.NORMAL);
 final Typeface bodyFont=Typeface.create("sans-serif-medium",Typeface.NORMAL);
 final Shader fade=new LinearGradient(0,0,950,0,new int[]{0xff061323,0xf409182b,0x4209182b,0x1009182b},new float[]{0,.36f,.73f,1},Shader.TileMode.CLAMP);
 final Shader bottomShade=new LinearGradient(0,315,0,500,0x00061726,0xdc061726,Shader.TileMode.CLAMP);
 void shade(Shader sh){pen.setColor(white);pen.setShader(sh);c.drawRect(0,0,1000,500,pen);pen.setShader(null);}
 void textAt(String str,float x,float baseline,float size,int color,float maxWidth){
 pen.setTextAlign(Paint.Align.LEFT);pen.setTextSize(size);pen.setColor(color);
 float width=pen.measureText(str);if(width>maxWidth)pen.setTextSize(size*maxWidth/width);
 c.drawText(str,x,baseline,pen);pen.setTextAlign(Paint.Align.CENTER);
 }
 void arrow(float x,float y,int dir,int color){
 line(x-4*dir,y-7,x+3*dir,y,2.6f,color);line(x+3*dir,y,x-4*dir,y+7,2.6f,color);
 }
 void speaker(){
 dot(940,45,23,0xab08192b);
 box(928,41,7,8,white);
 for(int i=0;i<6;i++)line(934+i,41-i,934+i,49+i,1.7f,white);
 if(sound){ring(937,45,8,-44,88,white,2);ring(937,45,13,-45,90,white,2);}
 else{line(944,41,952,49,2,white);line(952,41,944,49,2,white);}
 }
 void home(){
 shade(fade);shade(bottomShade);
 tile(58,24,194,44,0x9022384e);
 dot(82,46,15,0xff163149);dot(82,42,5,green);line(75,52,89,52,6,green);
 textAt(nick,107,52,17,white,105);
 line(225,50,233,42,4,mist);dot(223,52,1.5f,mist);line(235,39,236,40,2,mist);
 speaker();
 tile(790,23,108,44,0xe31b374c);label("Exit game",844,51,16,white);
 pen.setTypeface(titleFont);
 c.save();c.translate(57,0);c.skew(-.14f,0);c.translate(32,0);
 textAt("LAN",0,128,56,green,155);
 textAt("SHOOTER",0,195,78,white,393);
 c.restore();
 pen.setTypeface(bodyFont);
 tile(58,211,393,60,green);
 dot(89,241,17,0xff173d42);line(84,234,95,241,3,green);line(95,241,84,248,3,green);line(84,248,84,234,3,green);
 textAt("Solo Play",121,248,22,ink,147);
 textAt("OFFLINE  •  BOTS",278,246,14,0xff13413d,141);arrow(429,241,1,ink);
 textAt("ONLINE    /    PRIVATE ROOM",58,300,14,green,350);
 tile(58,311,190,57,0xff1b3a51);tile(261,311,190,57,0xff1b3a51);
 label("Create room",153,347,20,white);label("Join room",356,347,20,white);
 textAt("LAN    /    SAME WI-FI",58,397,14,mist,350);
 tile(58,408,190,57,0xf51b374c);tile(261,408,190,57,0xf51b374c);
 label("Host LAN",153,444,20,white);label("Join LAN",356,444,20,white);
 c.save();c.translate(794,236);c.scale(-5.4f,5.4f);fighter(0,0,.18f,green,true,2,0);c.restore();
 }
 void mapCard(int i){
 int x=51+(i%2)*218,y=121+(i/2)*151;
 int sx=i%2*887,sy=i/2*444;
 RectF frame=new RectF(x,y,x+202,y+135);
 if(i==level)tile(x-3,y-3,208,141,green);
 c.save();Path clip=new Path();clip.addRoundRect(frame,10,10,Path.Direction.CW);c.clipPath(clip);
 pen.setColor(white);c.drawBitmap(worlds,new Rect(sx+59,sy+4,sx+828,sy+438),frame,pen);
 box(x,y+96,202,39,0xe3081828);
 textAt(Match.maps[i],x+14,y+122,17,white,150);
 if(i==level){dot(x+180,y+116,10,green);line(x+175,y+116,x+179,y+120,2,ink);line(x+179,y+120,x+185,y+112,2,ink);}
 c.restore();
 }
 void setupMenu(){
 box(0,0,1000,500,0xf4091626);speaker();dot(67,45,22,0xff1a3248);arrow(68,45,-1,white);
 textAt(page==1?"Solo Play":page==3?"Private online room":"Host LAN",106,55,29,white,400);
 textAt("Arena",50,99,17,mist,130);
 for(int i=0;i<4;i++)mapCard(i);
 int rule=page==1?soloRule:game;
 String[] fields={"Mode","Kill limit",page==1?"Bots":"Weapons"};
 String[] values={Match.rules[rule],""+limit,page==1?""+bots:rule>=2?"Mode default":loot?"Pickups":"Armory"};
 for(int i=0;i<3;i++){
 int y=114+73*i;boolean locked=page!=1&&i==2&&rule>=2;
 textAt(fields[i],524,y+32,17,mist,110);
 tile(648,y,296,53,0xff182d41);
 label(values[i],796,y+34,19,locked?mist:white);
 if(!locked){arrow(674,y+26,-1,green);arrow(918,y+26,1,green);}
 }
 tile(524,356,420,65,green);
 label(page==1?"Play offline":page==3?"Create room":"Open room",734,397,22,ink);arrow(911,389,1,ink);
 String note=rule==2?"Tap the switch icon to advance after a kill.":rule==3?"Sniper rifles only.":page==1||loot?"Tap a pickup to trade your active gun.":"Choose any weapon from the armory.";
 label(note,734,453,15,mist);
 }
 void menu(){
 pen.setTypeface(bodyFont);
 if(page==0)home();else setupMenu();
 pen.setTypeface(Typeface.DEFAULT_BOLD);
 }
 void openRoom(String code){
 page=0;save();g=new Match(code.isEmpty()?2:3,"");active=g;g.room=code;g.loot=loot;
 g.setup(level,game,limit,bots,nick);g.start();invalidate();
 }
 // Shared in-game sheets, sized in dp so typing stays usable in landscape.
 int dp(int n){return round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable surface(int color,int radius,int edge){
 android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
 d.setCornerRadius(dp(radius));d.setColor(color);if(edge!=0)d.setStroke(dp(1),edge);return d;
 }
 LinearLayout row(boolean vertical){
 LinearLayout l=new LinearLayout(Arena.this);l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER_VERTICAL);return l;
 }
 void add(LinearLayout layout,View view,int width,int height,int margin){
 LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width>0?dp(width):width,height>0?dp(height):height,width==0?1:0);
 p.setMargins(dp(margin),dp(margin),dp(margin),dp(margin));layout.addView(view,p);
 }
 TextView caption(String t,int size,int color){
 TextView v=new TextView(Arena.this);v.setText(t);v.setTextSize(size);v.setTypeface(bodyFont);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);return v;
 }
 TextView button(String t,int color,Runnable action){
 TextView b=caption(t,16,color==green||color==orange?ink:white);
 b.setGravity(Gravity.CENTER);b.setTypeface(Typeface.DEFAULT_BOLD);b.setFocusable(true);
 android.graphics.drawable.StateListDrawable s=new android.graphics.drawable.StateListDrawable();
 s.addState(new int[]{android.R.attr.state_pressed},surface(color==green?0xff31c59e:0xff49677b,11,0));
 s.addState(new int[]{android.R.attr.state_focused},surface(color,11,white));
 s.addState(new int[]{},surface(color,11,0));b.setBackground(s);
 b.setOnClickListener(v->action.run());return b;
 }
 final int slate=0xff203d54;
 class Sheet extends Dialog{
 LinearLayout panel=row(true);
 Sheet(String title){
 super(Arena.this,android.R.style.Theme_Holo_Dialog_NoActionBar);
 requestWindowFeature(Window.FEATURE_NO_TITLE);setCanceledOnTouchOutside(true);
 Window w=getWindow();w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
 w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.72f);
 panel.setPadding(dp(14),dp(10),dp(14),dp(14));panel.setBackground(surface(0xff0c2032,20,0xff2b4860));
 ScrollView scroll=new ScrollView(Arena.this);scroll.addView(panel);setContentView(scroll);
 LinearLayout top=row(false);add(panel,top,-1,44,0);
 TextView heading=caption(title,20,white);heading.setTypeface(Typeface.DEFAULT_BOLD);add(top,heading,0,-1,4);
 TextView close=button("×",slate,this::dismiss);close.setContentDescription("Close");close.setTextSize(24);add(top,close,40,40,2);
 }
 void open(int width){
 show();getWindow().setLayout(min(dp(width),getResources().getDisplayMetrics().widthPixels-dp(28)),-2);
 }
 }
 class PinSheet extends Sheet{
 String pin="";TextView[] cells=new TextView[4];TextView submit,hint;
 PinSheet(){
 super("Join a room");
 LinearLayout body=row(false),left=row(true),keys=row(true);
 add(panel,body,-1,-2,0);add(body,left,0,-2,2);add(body,keys,0,-2,2);
 hint=caption("Enter the host’s 4-digit code",13,mist);add(left,hint,-1,32,3);
 LinearLayout digits=row(false);add(left,digits,-1,62,0);
 for(int i=0;i<4;i++){
 TextView v=cells[i]=caption("",28,white);v.setGravity(Gravity.CENTER);v.setTypeface(Typeface.DEFAULT_BOLD);add(digits,v,0,-1,3);
 }
 add(left,button("Paste code",slate,this::paste),-1,40,3);
 submit=button("Join room",green,this::go);add(left,submit,-1,48,3);
 for(int k=0;k<4;k++){
 LinearLayout line=row(false);add(keys,line,-1,52,0);
 for(int j=0;j<3;j++){
 int n=k*3+j+1;
 TextView key=button(n==10?"Clear":n==12?"⌫":n==11?"0":""+n,slate,()->press(n));
 key.setTextSize(n==10?13:21);if(n==12)key.setContentDescription("Delete digit");add(line,key,0,-1,3);
 }
 }
 setOnKeyListener((dialog,key,e)->{
 if(e.getAction()!=KeyEvent.ACTION_DOWN)return false;
 int n=Character.digit(e.getUnicodeChar(),10);
 if(n>=0)press(n==0?11:n);else if(key==KeyEvent.KEYCODE_DEL)press(12);
 else if(key==KeyEvent.KEYCODE_ENTER)go();else return false;
 return true;
 });refresh();
 }
 void press(int n){
 if(n==10)pin="";
 else if(n==12)pin=pin.substring(0,max(0,pin.length()-1));
 else if(pin.length()<4)pin+=(n==11?0:n);
 refresh();
 }
 void paste(){
 try{
 android.content.ClipData clip=((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip();
 if(clip!=null&&clip.getItemCount()>0){
 String t=String.valueOf(clip.getItemAt(0).getText()).trim();
 if(t.matches("[0-9]{4}")){pin=t;refresh();return;}
 }
 }catch(Exception ignored){}
 hint.setText("Copy a 4-digit code first");hint.setTextColor(orange);
 }
 void refresh(){
 hint.setText("Enter the host’s 4-digit code");hint.setTextColor(mist);
 for(int i=0;i<4;i++){
 cells[i].setText(i<pin.length()?pin.substring(i,i+1):"");
 cells[i].setBackground(surface(ink,10,i==pin.length()?green:0xff345067));
 }
 submit.setEnabled(pin.length()==4);submit.setAlpha(pin.length()==4?1f:.38f);
 }
 void go(){if(pin.length()==4&&isShowing()){dismiss();openRoom(pin);}}
 }
 void join(){new PinSheet().open(530);}
 void renamePilot(){editor(false);}
 Dialog chatBox;
 void compose(){editor(true);}
 void editor(boolean chat){
 final Match lobby=g;final int maxLen=chat?90:10;
 Sheet s=new Sheet(chat?"Room chat":"Player name");if(chat)chatBox=s;
 LinearLayout line=row(false);add(s.panel,line,-1,54,0);
 EditText field=new EditText(Arena.this);field.setSingleLine();field.setTextSize(17);field.setTextColor(white);
 field.setHintTextColor(mist);field.setHint(chat?"Message everyone…":"Your player name");
 field.setInputType(chat?16385:524289);field.setImeOptions((chat?4:6)|33554432|268435456);
 field.setBackground(surface(ink,11,green));field.setPadding(dp(12),0,dp(10),0);
 field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(maxLen)});
 add(line,field,0,-1,3);
 TextView help=caption("",12,mist);add(s.panel,help,-1,24,4);
 TextView send=button(chat?"Send":"Save",green,()->{
 String t=field.getText().toString().trim();
 if(t.isEmpty()||(!chat&&!Match.clean(t).equals(t)))return;
 if(chat){if(g==lobby&&lobby.inLobby)lobby.say(t);}
 else{nick=t;save();invalidate();}
 s.dismiss();
 });
 add(line,send,84,-1,3);
 field.addTextChangedListener(new android.text.TextWatcher(){
 public void beforeTextChanged(CharSequence t,int a,int b,int c){}
 public void onTextChanged(CharSequence t,int a,int b,int c){}
 public void afterTextChanged(android.text.Editable v){
 String t=v.toString().trim();boolean valid=chat||Match.clean(t).equals(t);
 help.setTextColor(valid?mist:orange);
 help.setText((chat?"Everyone in this room":"Letters, numbers, spaces and _")+"    "+v.length()+" / "+maxLen);
 send.setEnabled(valid&&!t.isEmpty());send.setAlpha(send.isEnabled()?1f:.4f);
 }});
 field.setText(chat?"":nick);if(!chat)field.selectAll();
 field.setOnEditorActionListener((v,id,e)->{
 if(id==4||id==6||(e!=null&&e.getKeyCode()==66&&e.getAction()==0)){if(send.isEnabled())send.performClick();return true;}return false;});
 s.getWindow().setSoftInputMode(5|16);s.open(510);field.requestFocus();
 field.post(()->{if(s.isShowing())((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(field,1);});
 }
 void history(){
 Sheet s=new Sheet("Recent messages");chatBox=s;
 ScrollView scroll=new ScrollView(Arena.this);LinearLayout log=row(true);scroll.addView(log);
 add(s.panel,scroll,-1,min(200,max(96,round(getHeight()/getResources().getDisplayMetrics().density)-172)),3);
 if(g.chat.length==0)add(log,caption("No messages yet",16,mist),-1,48,5);
 for(String entry:g.chat){
 String[] f=entry.split(":",3);if(f.length!=3)continue;
 LinearLayout bubble=row(true);bubble.setBackground(surface(slate,12,0));bubble.setPadding(dp(10),dp(5),dp(10),dp(6));
 add(log,bubble,-1,-2,3);add(bubble,caption(f[1]+(f[0].equals("0")?"  ·  HOST":""),13,green),-1,-2,1);
 add(bubble,caption(f[2],16,white),-1,-2,1);
 }
 add(s.panel,button("Write a message",green,()->{s.dismiss();if(g!=null&&g.inLobby)compose();}),-1,46,3);
 s.open(510);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
 }
 void exitPrompt(){
 final Match current=g;
 boolean app=current==null,host=!app&&current.mode==2,solo=!app&&current.mode==1;
 Sheet s=new Sheet(app?"Exit LAN Shooter?":host?"Close room for everyone?":solo?"Solo match paused":current.inLobby?"Leave room?":"Leave match?");
 String message=app?"Your name and settings are saved.":host?"All players will disconnect and this room will close.":solo?"Resume the match or end it and return to the menu.":"You’ll return to the main menu. Other players can keep playing.";
 TextView note=caption(message,16,mist);note.setPadding(0,dp(10),0,dp(12));add(s.panel,note,-1,-2,5);
 LinearLayout actions=row(false);add(s.panel,actions,-1,54,0);
 add(actions,button(app?"Keep playing":solo?"Resume":"Stay",slate,s::dismiss),0,-1,3);
 add(actions,button(app?"Exit game":host?"Close room":solo?"End match":"Leave",orange,()->{
 s.dismiss();if(current!=g)return;if(app){save();finish();}else stop();}),0,-1,3);
 if(solo){current.pauseSolo(2,true);s.setOnDismissListener(dialog->current.pauseSolo(2,false));}
 s.open(450);
 }
 void menuTap(float x,float y){
 if(near(x,y,940,45,30)){sound=!sound;save();if(sound)effect(3,1);invalidate();return;}
 if(page==0){
 if(x>=790&&x<=898&&y>=18&&y<=74){exitPrompt();return;}
 if(x>=58&&x<=252&&y>=20&&y<=73){renamePilot();return;}
 if(x>=58&&x<=451&&y>=211&&y<=271){page=1;invalidate();return;}
 if(y>=311&&y<=368){if(x>=58&&x<=248)page=3;else if(x>=261&&x<=451)join();invalidate();return;}
 if(y>=408&&y<=465){if(x>=58&&x<=248)page=2;else if(x>=261&&x<=451)play(3,"");invalidate();return;}
 }else{
 if(near(x,y,67,45,32)){page=0;invalidate();return;}
 for(int i=0;i<4;i++){
 int sx=51+(i%2)*218,sy=121+(i/2)*151;
 if(x>=sx&&x<=sx+202&&y>=sy&&y<=sy+135)level=i;
 }
 if(x>=648&&x<=944&&y>=114&&y<=313&&(y-114)%73<=53){
 int dir=x<733?-1:1,row=(int)((y-114)/73);
 if(row==0){if(page==1)soloRule=(soloRule+dir+4)%4;else game=(game+dir+4)%4;}
 if(row==1)limit=dir>0?(limit==5?10:limit==10?20:5):(limit==5?20:limit==20?10:5);
 if(row==2){if(page==1)bots=(bots+dir+6)%7+1;else if(game<2)loot=!loot;}
 }
 if(x>=524&&x<=944&&y>=356&&y<=421){if(page==3)openRoom("");else{int mode=page==1?1:2;page=0;save();play(mode,"");}return;}
 }
 save();invalidate();
 }
 void score(){
 tile(255,58,490,390,0xf8091725);
 label(g.winner<0?"SCOREBOARD":g.rule==1?(g.winner%2==0?"MINT WINS":"ORANGE WINS"):g.me==g.winner?"YOU WIN":g.p[g.winner]==null?"ROUND OVER":g.p[g.winner].name+" WINS",500,103,26,green);
 label("PLAYER",389,140,14,white);label("KILLS",556,140,14,white);label("DEATHS",666,140,14,white);
 int y=170;boolean[] shown=new boolean[8];
 for(int k=0;k<8;k++){int id=-1;for(int i=0;i<8;i++)if(!shown[i]&&g.p[i]!=null&&(id<0||g.p[i].k>g.p[id].k))id=i;
 if(id<0)break;shown[id]=true;Match.P q=g.p[id];int col=colors[g.side(id)];
 if(id==g.me)tile(268,y-20,464,27,0xff174738);
 label((id==g.me?"• ":"")+(q.name.equals("Pilot")?"Pilot "+(id+1):q.name),389,y,18,col);label(""+q.k,556,y,18,col);label(""+q.deaths,666,y,18,col);y+=30;}
 label(g.winner<0?"Tap the chart icon to close":"Next round in "+((g.end+49)/50),500,430,16,white);
 }
 Board(){super(Arena.this);init();pen.setStrokeCap(Paint.Cap.ROUND);pen.setTypeface(Typeface.DEFAULT_BOLD);pen.setTextAlign(Paint.Align.CENTER);}
 void release(){pickFinger=L=R=-1;choices[0]=choices[1]=0;lx=ly=rx=ry=0;if(g!=null){g.firing=false;g.move=g.lift=0;}}
 WifiRooms rooms;
 void leavePrompt(){
 if(g==null||!g.live){stop();return;}
 release();exitPrompt();
 }
 void stop(){
 if(g!=null&&g.online){if(active==g)active=null;prefs.edit().remove("session").remove("saved").apply();}
 if(chatBox!=null)chatBox.dismiss();scoped=armory=follow=false;zoom=1;release();if(g!=null)g.live=false;if(rooms!=null)rooms.close();rooms=null;g=null;stats=false;invalidate();}
 void play(int mode,String ip){g=new Match(mode,ip);g.online=false;g.inLobby=false;g.connected=mode!=3;g.loot=loot;g.setup(level,mode==1?soloRule:game,limit,bots,nick);if(mode>1)rooms=new WifiRooms(getApplicationContext(),g);
 if(mode==3){g.wifi=s->{Object n=wifiNet();if(n!=null)Class.forName("android.net.Network").getMethod("bindSocket",java.net.DatagramSocket.class).invoke(n,s);};
 g.route=addr->{try{Object n=wifiNet();if(n!=null)return ((javax.net.SocketFactory)Class.forName("android.net.Network").getMethod("getSocketFactory").invoke(n)).createSocket();}catch(Exception ignored){}return new java.net.Socket();};}
 g.start();invalidate();}
 Object wifiNet(){
 try{
 android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
 Class<?> cl=android.net.ConnectivityManager.class, nc=Class.forName("android.net.Network");
 for(Object net:(Object[])cl.getMethod("getAllNetworks").invoke(cm)){
 android.net.NetworkInfo info=(android.net.NetworkInfo)cl.getMethod("getNetworkInfo",nc).invoke(cm,net);
 if(info!=null&&info.getType()==1&&info.isConnected()){
 return net;}}}catch(Exception ignored){}return null;}
 long copiedUntil;
 void lobby(){
 String[] list=g.roster,lines=g.chat;
 box(0,0,1000,500,0xed071421);pen.setTypeface(bodyFont);
 textAt("Private room",38,58,31,white,285);
 tile(510,17,384,55,0xff18334a);
 textAt("CODE",530,51,14,mist,60);label(g.room,665,55,30,green);tile(773,24,111,41,0xff24465c);label(System.nanoTime()<copiedUntil?"Copied ✓":"Copy code",828,50,15,green);
 icon(958,26,6,0,false);
 tile(36,90,332,303,0xff102639);tile(384,90,580,303,0xff102639);
 textAt("PLAYERS   "+list.length+" / 8",57,123,16,green,240);
 for(int i=0;i<list.length;i++){
 int idx=list[i].charAt(0)-48,y=155+i*31;
 if(idx==g.slot)tile(45,y-21,313,29,0xff16443e);
 dot(61,y-6,6,colors[idx]);
 textAt(list[i].substring(2),81,y,18,white,154);
 String tag=idx==0?(g.slot==0?"HOST · YOU":"HOST"):idx==g.slot?"YOU":"";
 textAt(tag,245,y,14,idx==0?green:mist,108);
 }
 textAt("ROOM CHAT",405,123,16,green,200);
 tile(806,97,141,36,slate);label("History",876,121,16,white);
 if(lines.length==0){label("Say hello before the match",674,233,19,mist);}
 for(int i=max(0,lines.length-5),y=160;i<lines.length;i++,y+=35){
 String[] f=lines[i].split(":",3);
 textAt(f[1],405,y,16,colors[f[0].charAt(0)-48],112);
 pen.setTextSize(17);
 String snippet=android.text.TextUtils.ellipsize(f[2],new android.text.TextPaint(pen),401,android.text.TextUtils.TruncateAt.END).toString();
 textAt(snippet,536,y,17,white,405);
 }
 tile(398,329,552,50,0xff1c3a52);tile(859,334,85,40,green);label("Chat",901,360,17,ink);
 textAt(g.outbox.isEmpty()?"Write a message…":"Sending…",416,361,17,mist,380);
 boolean host=g.mode==2,can=host&&list.length>=2&&!g.starting;
 tile(36,409,332,62,can?green:0xff233c50);
 label(!host?"Waiting for host":g.starting?"Starting…":can?"Start match":"Waiting for players",202,448,20,can?ink:white);
 textAt(host?Match.maps[g.map]+"   /   "+Match.rules[g.rule]+"   /   First to "+g.goal:"The host will start the match.",402,447,18,white,538);
 pen.setTypeface(Typeface.DEFAULT_BOLD);
 }
 void lobbyTap(float x,float y){
 if(y<80&&x>=510&&x<=894){
 ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("Room",g.room));
 copiedUntil=System.nanoTime()+1600000000L;
 }else if(x>=384&&x<=964&&y>=90&&y<329)history();
 else if(x>=384&&x<=964&&y>=329&&y<=393)compose();
 else if(x>=36&&x<=368&&y>=409&&y<=471&&g.mode==2&&g.roster.length>=2)g.starting=true;
 }
 void box(float x,float y,float w,float h,int col){pen.setColor(col);c.drawRect(x,y,x+w,y+h,pen);}
 void dot(float x,float y,float r,int col){pen.setColor(col);c.drawCircle(x,y,r,pen);}
 void line(float x,float y,float u,float v,float w,int col){pen.setStrokeWidth(w);pen.setColor(col);c.drawLine(x,y,u,v,pen);}
 void label(String t,float x,float y,float s,int col){pen.setColor(col);pen.setTextSize(s);c.drawText(t,x,y,pen);}
 Bitmap worlds=BitmapFactory.decodeResource(getResources(),getResources().getIdentifier("worlds","raw",getPackageName()));
 float cx,cy,zoom=1;boolean scoped,armory,follow;
 int[] edge={0xffa9ec67,0xffb5faff,0xffffb236,0xff4cfaff},surface={0xff2c5645,0xff4071a0,0xff714234,0xff534574};
 int[] barrel=Match.muzzle;
 final int[] anchor={3,4,2,6,9,4,3,3,3,4,6,9};
 final Bitmap[] sprites=new Bitmap[12];
 final RectF spriteBox=new RectF();
 String[] types={"Assault","Shotgun","Sniper","SMG","Revolver","Minigun","Marksman","Rail rifle","Launcher","Carbine","Heavy shot","Auto pistol"};
 String power(int i){return (Match.zoom[i]/10)+"."+(Match.zoom[i]%10)+"×";}
 void sky(){
 int env=g==null?level:g.map;
 int u=887*(env%2),v=(env/2)*444;
 float x=g==null?0:min(114,max(0,(cx-420)*.09f)),y=g==null?0:min(60,max(0,(cy-200)*.11f));
 pen.setColor(white);c.drawBitmap(worlds,new Rect(u+3,v+3,u+884,v+440),new RectF(-x,-y,1120-x,561-y),pen);
 if(g!=null){
 box(0,0,1000,500,0x4605162c);
 float t=android.os.SystemClock.uptimeMillis()%60000/1000f;
 for(int i=0;i<65;i++){float a=(i*167+t*(9+i%5))%1000,b=(i*127+t*(23+i%13))%500;
 if(env==3)line(a,b,a-3,b+12,1,0x66ffffff);else dot(a,env==2?500-b:b,i%3+1,env==2?0xcaffaa54:env==0?0x88fff4a4:0xbaffffff);}
 }
 }
 Bitmap scene; int sceneMap=-1;
 int[] earth={0xff766656,0xff557ca1,0xff5d4143,0xff403766};
 void poly(Path p,int color,float weight){
 pen.setColor(0xff182132);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(weight);c.drawPath(p,pen);
 pen.setColor(color);pen.setStyle(Paint.Style.FILL);c.drawPath(p,pen);
 }
 void palm(int x,int y){
 int u=x-13,v=y-80;line(x,y,u,v,11,ink);line(x,y,u,v,7,0xff855437);
 for(int i=-2;i<=2;i++){Path f=new Path();f.moveTo(u,v);f.quadTo(u+12*i,v-45,u+i*28+5,v+abs(i)*14-22);f.lineTo(u+i*10+4,v-10);f.lineTo(u+i*10,v+3);f.close();poly(f,i%2==0?0xff377e47:0xff8ebc40,3);}
 dot(u-4,v+2,5,0xff653c23);dot(u+4,v+4,5,0xff653c23);
 }
 void terrain(int x,int y,int end,int bottom,boolean solid){
 int env=g.map,w=end-x,e=edge[env],s=earth[env];
 java.util.Random r=new java.util.Random(313*x+y);
 Path p=new Path();p.moveTo(x+5,y);p.lineTo(end-5,y);
 for(int b=y+6;b<bottom;b+=17)p.lineTo(end-3+r.nextInt(8),b);
 p.lineTo(end-6,bottom);
 for(int a=end-14;a>x+7;a-=19)p.lineTo(a,bottom-4+r.nextInt(solid?11:6));
 p.lineTo(x+6,bottom);
 for(int b=bottom-6;b>y;b-=16)p.lineTo(x-4+r.nextInt(9),b);
 p.close();poly(p,solid?s:0xff273044,5);
 c.save();c.clipPath(p);
 if(solid){
 for(int j=y+11;j<bottom+20;j+=26)for(int i=x+4;i<end;i+=35){
 int u=i+r.nextInt(21),v=j+r.nextInt(18);float rad=4+r.nextInt(12);
 Path stone=new Path();
 for(int k=0;k<6;k++){double a=k*PI/3+.35;float xx=u+(float)cos(a)*rad,yy=v+(float)sin(a)*(rad*.7f+r.nextInt(6));if(k==0)stone.moveTo(xx,yy);else stone.lineTo(xx,yy);}
 stone.close();poly(stone,r.nextBoolean()?surface[env]:s,2);line(u-rad*.55f,v-rad*.55f,u+rad*.34f,v-rad*.65f,2,0x66ffffff);
 }
 box(x,bottom-13,w,18,0x55091625);
 }
 box(x,y,w,9,0x9008121d);c.restore();
 line(x+4,y,end-4,y,5,e);
 if(env==0&&solid&&w>205&&y<915)palm(x+w/3,y);
 for(int i=x+9;i<end-10;i+=13){
 if(env==0){Path leaf=new Path();leaf.moveTo(i-8,y+2);leaf.lineTo(i-12,y-7);leaf.lineTo(i,y-3);leaf.lineTo(i+4,y-7-r.nextInt(10));leaf.lineTo(i+8,y+4);leaf.close();poly(leaf,r.nextBoolean()?0xff6cb74d:e,2);
 if(r.nextInt(4)==1){int len=12+r.nextInt(36);line(i,bottom,i-2,bottom+len,3,0xff235538);for(int j=5;j<len;j+=9)dot(i+(j%2==0?2:-3),bottom+j,4,0xff71ac44);}}
 if(env==1){line(i-5,y,i+7,y,6,white);Path ic=new Path();ic.moveTo(i-5,bottom);ic.lineTo(i+4,bottom);ic.lineTo(i,bottom+7+r.nextInt(24));ic.close();poly(ic,e,1);}
 if(env==2)line(i,y+4,i-5,y+10,4,orange);
 if(env==3)box(i,y+6,7,3,0xffff74cb);
 }}
 void landscape(){
 if(scene==null||sceneMap!=g.map){
 sceneMap=g.map;Canvas actual=c;
 if(scene==null)scene=Bitmap.createBitmap(2080,1140,Bitmap.Config.ARGB_8888);
 scene.eraseColor(0);c=new Canvas(scene);
 for(int[] r:Match.walls[g.map])terrain(r[0],r[1],r[2],r[3],true);
 for(int[] r:Match.levels[g.map])terrain(r[0],r[2],r[1],r[2]+(r[2]==960?180:15),r[2]==960);
 c=actual;
 }
 pen.setColor(white);c.drawBitmap(scene,0,0,pen);
 }
 void drawWeapon(int w,float x,float y,float size){
 spriteBox.set(x-size,y-14*size,x+(barrel[w]+1)*size,y+14*size);
 pen.setColor(white);pen.setFilterBitmap(true);
 c.drawBitmap(sprites[w],null,spriteBox,pen);
 }
 void previewGun(int w,float x,float y,float size){
 drawWeapon(w,x-barrel[w]*size/2,y,size);
 }
  void man(float x,float y,float a,int col,boolean jet){fighter(x,y,a,col,jet,2,0);}
 void fighter(float x,float y,float a,int col,boolean jet,int w,int shot){
 int d=cos(a)<0?-1:1;c.save();c.translate(x,y);c.scale(d,1);
 float k=jet?-5:0;
 if(jet){float len=28+android.os.SystemClock.uptimeMillis()%130/10f;line(-10,5,-14,len,8,0x77ff9134);line(-10,5,-13,len-3,5,orange);line(-10,5,-12,len-8,3,white);}
 line(-10,-5,-10,6,10,ink);line(-11,-4,-11,4,5,col);
 line(0,5,-7,14,6,ink);line(-7,14,-9,21+k,5,ink);line(0,5,6,13+k,6,ink);line(6,13+k,8,21,5,ink);
 line(-10,21+k,-6,21+k,4,col);line(7,21,11,21,4,col);
 line(0,-7,0,7,10,ink);box(-4,4,8,2,col);
 dot(0,-14,12,ink);dot(-1,-16,9,0xff26354a);line(1,-14,9,-14,6,col);line(4,-15,8,-15,1,white);
 line(-10,-18,6,-21,3,col);line(-9,-18,-17,-13,2,col);
 c.rotate((float)toDegrees(atan2(sin(a),abs(cos(a)))));line(0,-2,10,6,5,ink);line(10,6,w==4||w==11?14:20,4,4,col);
 c.translate(anchor[w]-shot,0);drawWeapon(w,0,0,1);
 if(shot>0){int l=barrel[w];int flare=w==7?0xff65f9ff:w==8?0xffff793e:0xffffdd77;
 dot(l+5,0,shot*3+2,(flare&0xffffff)|0x62000000);
 line(l,0,l+shot*4,0,3,flare);line(l,0,l+shot*2,0,1.6f,white);}
 c.restore();
 }
 long cameraTime;
 void camera(Match.P m){
 Match.Pose local=g.view(g.me);
 float mx=local==null?m.x:local.x,my=local==null?m.y:local.y,angle=local==null?m.a:local.a;
 long stamp=System.nanoTime();
 float blend=1-(float)exp(-min(.08f,(stamp-cameraTime)/1e9f)*(scoped?16:23));
 cameraTime=stamp;
 float target=1.18f/(scoped?(Match.zoom[m.gun]/10f):1);
 zoom+=(target-zoom)*blend;
 float reach=scoped?254:72;
 float px=mx+reach*(float)cos(angle)/zoom,py=my+reach*.5f*(float)sin(angle)/zoom;
 cx=follow?cx+(px-cx)*blend:mx;cy=follow?cy+(py-cy)*blend:my;follow=true;
 cx=max(475/zoom,min(Match.W-475/zoom,cx));cy=max(196/zoom,min(Match.H-209/zoom,cy));
 c.save();c.translate(500,266);c.scale(zoom,zoom);c.translate(-cx,-cy);
 box(-300,-300,300,1660,0xcc081623);box(Match.W,-300,300,1660,0xcc081623);
 landscape();
 if(scoped&&m.dead==0){
 float u=(float)cos(angle),v=(float)sin(angle),dist=35;
 for(;dist<min(660/zoom,Match.speed[m.gun]*Match.range[m.gun]);dist+=6){
 float dx=mx+u*dist,dy=my+v*dist;if(dx<0||dx>2080||dy<0||dy>960||g.rock(dx,dy))break;}
 line(mx,my,mx+dist*u,my+dist*v,1.6f/zoom,0x88ffdb80);
 float f=min(dist,282/zoom),x=mx+f*u,y=my+f*v;
 c.save();c.translate(x,y);c.scale(1/zoom,1/zoom);dot(0,0,3,orange);
 for(int j=0;j<4;j++){line(7,0,18,0,3,ink);line(7,0,18,0,1.6f,white);c.rotate(90);}c.restore();
 }}
 void pickups(boolean ground){
 for(Match.Drop d:g.items)if(d!=null&&d.wait==0&&(d.life>0)==ground){
 c.save();c.translate(d.x,d.y);
 if(d.kind==Match.MED){
 tile(-15,-8,30,24,ink);tile(-13,-6,26,20,green);box(-2,-3,4,14,ink);box(-7,2,14,4,ink);
 }else{
 int tint=ground?0xff76efff:0xffffd15e;
 float size=min(.92f,47f/(barrel[d.kind]+2));
 line(-20,22,20,22,4,ink);line(-19,22,19,22,2,tint);
 tile(-25,-2,50,24,0xb40a1625);
 previewGun(d.kind,0,10,size);
 if(ground){
 box(-20,24,40,2,ink);box(-20,24,4*d.life,2,tint);
 }
 }
 c.restore();
 }}
 int pickFinger=-1,pickKey,pickSlot;
 int[] choices=new int[2];
 void showChoices(Match.P m){
 choices[0]=choices[1]=0;
 Match.Drop first=g.nearby(m);if(first==null)return;
 option(first,m,0);
 Match.Drop second=g.nearby(m,first);if(second!=null)option(second,m,1);
 }
 void option(Match.Drop d,Match.P m,int slot){
 choices[slot]=d.key;
 int y=410-59*slot;
 int tint=d.life>0?0xff76efff:0xffffd15e;
 tile(466,y,202,50,0x99081929);
 line(488,y+9,488,y+29,3,tint);line(481,y+22,488,y+29,3,tint);line(495,y+22,488,y+29,3,tint);line(480,y+36,496,y+36,3,tint);
 label(Match.guns[d.kind],566,y+21,16,tint);
 label("− "+Match.guns[m.gun],566,y+39,13,white);
 if(d.life>0)label(d.life+"s",643,y+31,14,tint);
 }
 void command(int a){g.controls=(((g.controls&252)+4)&252)|a;}
 void inputAction(int action){
 synchronized(g){
 if(g.mode==1&&g.collecting()){
 Match.P q=g.p[0];if(q.dead!=0)return;
 if(action==1){g.swap(q);return;}
 g.take(q,g.target);
 return;
 }
 g.gun=(((g.gun&252)+4)&252)|action;
 }}
 void radar(){
 c.save();c.translate(-178,-322);tile(191,368,142,79,0x990b1a2d);
 for(int[] r:Match.walls[g.map])box(197+r[0]*.0625f,376+r[1]*.064f,(r[2]-r[0])*.0625f,(r[3]-r[1])*.064f,0xff687b8b);
 for(Match.Drop d:g.items)if(d!=null&&d.wait==0){float x=197+d.x*.0625f,y=376+d.y*.064f;if(d.kind==Match.MED){box(x-3,y-1,6,2,green);box(x-1,y-3,2,6,green);}else box(x-2,y-2,4,4,d.life>0?0xff75eaff:0xffffcd57);}
 for(int i=0;i<8;i++)if(g.p[i]!=null&&g.p[i].dead==0){float x=197+g.p[i].x*.0625f,y=376+g.p[i].y*.064f;if(i==g.me)dot(x,y,6,white);dot(x,y,4,colors[g.side(i)]);}c.restore();
 }
 void weapons(){
 tile(163,49,674,402,0xf3091725);label("ARMORY     /     SELECT WEAPON",500,86,21,white);
 for(int i=0;i<12;i++){int x=179+(i%4)*162,y=104+(i/4)*109;tile(x,y,155,100,g.gun==i?0xff346358:0xff263a50);
 previewGun(i,x+77,y+30,2.06f);
 label(Match.guns[i],x+77,y+67,18,white);label(types[i]+"  •  "+power(i),x+77,y+88,13,green);}
 }
 final RectF arcRect=new RectF();
 void ring(float x,float y,float radius,float angle,float sweep,int color,float width){
 arcRect.set(x-radius,y-radius,x+radius,y+radius);
 pen.setStyle(Paint.Style.STROKE);pen.setColor(color);pen.setStrokeWidth(width);
 c.drawArc(arcRect,angle,sweep,false,pen);pen.setStyle(Paint.Style.FILL);
 }
 boolean near(float x,float y,int u,int v,int r){return (x-u)*(x-u)+(y-v)*(y-v)<=r*r;}
 void icon(int x,int y,int kind,float progress,boolean active){
 c.save();c.translate(x,y);
 int fg=active?green:white;
 float radius=kind>=5?20:30;
 dot(0,0,radius,active?0x990e423e:0x75061624);
 ring(0,0,radius,0,360,active?green:0xb0ffffff,1.5f);
 if(progress>0)ring(0,0,radius,-90,progress*360,orange,3);
 if(kind==0){
 ring(0,0,13,0,360,fg,2.6f);dot(0,0,2.4f,fg);
 for(int j=0;j<4;j++){line(0,-18,0,-8,2.6f,fg);c.rotate(90);}
 }else if(kind==1){
 for(int j=0;j<2;j++){line(-14,-6,14,-6,3,fg);line(14,-6,7,-13,3,fg);line(14,-6,7,1,3,fg);c.rotate(180);}
 }else if(kind==2){
 c.rotate(24);tile(-10,-8,20,24,fg);
 for(int j=-1;j<=1;j++)line(-10,4+j*6,10,4+j*6,1.6f,ink);
 line(-3,-8,-3,16,1.6f,ink);line(3,-8,3,16,1.6f,ink);
 box(-5,-14,10,5,fg);line(-6,-15,8,-15,2.6f,fg);line(8,-15,15,-1,2.6f,fg);
 ring(-10,-14,4,0,360,fg,1.7f);
 }else if(kind==3){
 ring(0,0,15,-44,289,fg,2.7f);line(-6,-14,-5,-7,2.6f,fg);line(-6,-14,1,-17,2.6f,fg);
 for(int i=-1;i<=1;i++){line(6*i,-4,6*i,4,4,fg);line(6*i,8,6*i,8,4,fg);dot(6*i,-7,1.4f,fg);}
 }else if(kind==4){
 c.rotate(-28);
 for(int i=0;i<4;i++)line(-10+i*6,-8-(i==1?3:0),-10+i*6,0,5,fg);
 box(-12,3,23,7,fg);box(-9,11,17,5,fg);line(13,-2,7,6,5,fg);line(13,-2,3,-2,4,fg);
 }else if(kind==5){
 for(int j=0;j<3;j++)box(-10+8*j,j==1?-10:j==0?-3:1,5,j==1?19:j==0?12:8,fg);
 }else{
 line(-3,-10,-10,-10,2.5f,fg);line(-10,-10,-10,10,2.5f,fg);line(-10,10,-3,10,2.5f,fg);
 line(-4,0,11,0,2.5f,fg);line(5,-6,11,0,2.5f,fg);line(5,6,11,0,2.5f,fg);
 }
 c.restore();
 }
 void pad(int x,float dx,float dy,int col){
 dot(x,395,60,0x43061624);ring(x,395,60,0,360,0x99ffffff,2);
 dot(x+dx,395+dy,23,(col&0xffffff)|0xb0000000);ring(x+dx,395+dy,23,0,360,0x8fffffff,1.5f);
 }
 void controls(Match.P m){
 pad(106,lx,ly,green);pad(894,rx,ry,orange);
 icon(894,275,0,0,scoped);
 icon(766,275,3,m.reload/(m.gun==8?70f:45f),false);
 if(g.rule<2)icon(750,355,2,m.grenade/250f,false);
 if(g.rule!=3)icon(225,318,4,m.punch/32f,false);
 if(g.rule<2||g.rule==2&&m.gun!=m.k%12)icon(750,438,1,0,g.rule==2);
 if(g.collecting())showChoices(m);
 tile(609,6,242,34,0x85071523);
 previewGun(m.gun,650,23,1.09f);label(Match.guns[m.gun],710,28,13,white);int ammo=g.visibleAmmo(m);label(ammo+"/"+Match.capacity[m.gun],770,28,14,ammo==0?orange:green);
 label(power(m.gun),825,28,13,scoped?green:white);
 }

 protected void onDraw(Canvas canvas){
 long stamp=System.nanoTime();

 c=canvas;c.drawColor(ink);scale=min(getWidth()/1000f,getHeight()/500f);ox=(getWidth()-1000*scale)/2;oy=(getHeight()-500*scale)/2;c.translate(ox,oy);c.scale(scale,scale);c.clipRect(0,0,1000,500);sky();
 if(g==null){menu();return;}
  synchronized(g){
 if(chatBox!=null&&chatBox.isShowing()&&(!g.live||!g.inLobby)){chatBox.dismiss();chatBox=null;}
 if(g.live&&g.online&&g.connected&&g.inLobby){lobby();postInvalidateOnAnimation();return;}
 if(!g.live){
 tile(223,123,554,254,0xfa102639);
 label(g.status.isEmpty()?"Room closed":g.status,500,197,21,white);
 label(g.online&&g.mode==3?"Check the code with your host and try again.":"Check your connection and try again.",500,235,16,mist);
 tile(260,278,225,56,slate);label("Main menu",372,314,18,white);
 tile(515,278,225,56,green);label(g.online&&g.mode==3?"Enter code":"Try again",628,314,18,ink);
 return;
 }
 if(!g.connected||g.mode==2&&g.alone()){
 tile(204,74,592,352,0xfa0c2032);
 boolean alone=g.connected&&g.mode==2;
 ring(500,139,27,0,360,slate,5);
 ring(500,139,27,(stamp/3000000L)%360,105,green,5);
 label(alone?(g.online?"Waiting for players":"LAN room open"):g.status,500,216,23,white);
 label(g.online?(g.waitingHost?"Your spot is saved while the host reconnects.":"Connecting to the room service…"):"Use the same Wi-Fi network or hotspot.",500,262,17,mist);
 if(!g.online)label(g.mode==2?"Friends can now tap Join LAN.":"Ask a friend to tap Host LAN.",500,292,16,mist);
 tile(386,332,228,56,slate);label(alone?"Close room":"Cancel",500,367,19,white);
 postInvalidateOnAnimation();return;
 }
 g.animateGuest();g.hostView();
 Match.P m=g.p[g.me];if(m.dead>0)follow=false;camera(m);
 pickups(false);
  int boom=0;
 for(int layer=0;layer<2;layer++)for(Match.B b:layer==0?g.bs:g.tracers){
 if(layer==0&&g.predicting&&b.id==g.me&&b.type>=0&&b.type<12)continue;
 if(b.type==21){boom++;dot(b.x,b.y,12+b.age*8,0x55ff752f);dot(b.x,b.y,6+b.age*4,0x99ffd266);}
 else if(b.type==20){dot(b.x,b.y,8,orange);dot(b.x,b.y,5,ink);}
 else if(b.type==8){line(b.x,b.y,b.x-2*b.u,b.y-2*b.v,8,orange);dot(b.x,b.y,6,white);}else line(b.x,b.y,b.x-b.u*.81f,b.y-b.v*.81f,b.type==2?5:3,colors[g.side(b.id)]);}
 if(boom>prevBoom)effect(2,1);prevBoom=boom;
 int count=0;
 for(int i=0;i<8;i++){Match.P q=g.p[i];if(q==null)continue;count++;if(q.dead>0)continue;
 Match.Pose view=g.view(i);float x=view==null?q.x:view.x,y=view==null?q.y:view.y;int col=colors[g.side(i)];if(q.shield>0)dot(x,y,28,0x44ffffff);if(q.flash>0||stamp<g.impactUntil[i])dot(x,y,21,0x88ff5433);
 fighter(x,y,view==null?q.a:view.a,col,q.jet,q.gun,i==g.me&&g.predicting?g.flash:q.shot);if(q.punch>21){pen.setStyle(Paint.Style.STROKE);pen.setColor(white);pen.setStrokeWidth(3);c.drawCircle(x,y,(33-q.punch)*5,pen);pen.setStyle(Paint.Style.FILL);}
 c.save();c.translate(x,y-28);float z=max(.9f,1/zoom);c.scale(z,z);
 String tag=i==g.me?"YOU":q.name.equals("Pilot")?"P"+(i+1):q.name;
 float w=max(40,tag.length()*9+9);tile(-w/2,-21,w,20,0xde081624);label(tag,0,-7,12,col);
 box(-w/2,-3,w,3,ink);box(-w/2,-3,q.hp*w/100f,3,col);
 if(stamp<g.pendingUntil[i]&&g.pendingDamage[i]>0){
 float amount=min(q.hp,g.pendingDamage[i])*w/100f;
 box(-w/2+q.hp*w/100f-amount,-3,amount,3,orange);
 }
 c.restore();
 }
 pickups(true);c.restore();radar();
 if(g.predicting?g.localSounds!=heardShots:m.shot>prevShot)effect(0,m.gun==2?.6f:m.gun==3?1.3f:1);if(m.hp<prevHP)effect(1,1);if(m.k>prevWins)effect(3,1);
 heardShots=g.localSounds;prevShot=m.shot;prevHP=m.hp;prevWins=m.k;
 tile(12,6,231,34,0x85071523);label("HP "+m.hp,50,29,16,white);box(90,19,138,8,0xff36526a);box(90,19,max(0,m.hp)*1.38f,8,m.hp<=30?orange:green);
 tile(393,6,214,34,0x85071523);
 label(g.rule==1?"MINT "+g.scores[0]+"   /   "+g.scores[1]+" ORANGE":Match.rules[g.rule]+"   "+m.k+" / "+g.goal,500,29,16,white);
 icon(887,26,5,0,stats);icon(958,26,6,0,false);
 if(stats){tile(344,451,312,34,0xf8091725);label(g.mode==1?"Solo Play   •   "+g.botCount+(g.botCount==1?" bot":" bots"):(g.online?"Room  "+g.room:"LAN")+"   •   "+count+" / 8 players",500,474,16,green);}
 if(g.winner>=0||stats)score();
 else if(m.dead>0){
 release();armory=false;scoped=false;
 dot(500,245,40,0x93071523);ring(500,245,38,-90,m.dead*3.6f,green,3);
 label(""+((m.dead+19)/20),500,256,32,white);
 }else if(armory)weapons();else controls(m);
 }
  postInvalidateOnAnimation();
 }
 public boolean onTouchEvent(MotionEvent e){
 int a=e.getActionMasked(),n=e.getActionIndex(),id=e.getPointerId(n);float x=(e.getX(n)-ox)/scale,y=(e.getY(n)-oy)/scale;
 if(g==null){if(a==0)menuTap(x,y);return true;}
  if(a==3){release();return true;}
 if((a==0||a==5)&&!g.live){
 if(y>=278&&y<=334){
 if(x>=260&&x<=485)stop();
 else if(x>=515&&x<=740){Match old=g;stop();if(old.online){if(old.mode==3)join();else openRoom("");}else play(old.mode,"");}
 }
 return true;}
 if(a==0||a==5){if(near(x,y,958,26,30)){leavePrompt();return true;}if(!g.connected||g.mode==2&&g.alone()&&!(g.online&&g.inLobby)){
 if(x>=386&&x<=614&&y>=332&&y<=388){if(g.connected||g.online&&!g.key.isEmpty())leavePrompt();else stop();}
 return true;
 }
 if(g.online&&g.inLobby){lobbyTap(x,y);return true;}if(g.mode==2&&g.alone())return true;
 if(near(x,y,887,26,30)){armory=false;stats=!stats;release();return true;}
 if(stats||g.winner>=0||g.p[g.me].dead>0)return true;
 if(armory){int row=(int)((y-104)/109),column=(int)((x-179)/162);if(x>=179&&x<827&&y>=104&&y<431)g.gun=row*4+column;armory=false;return true;}
 if(near(x,y,894,275,37)){scoped=!scoped;return true;}
 if(near(x,y,766,275,37)){command(1);return true;}
 if(g.rule!=3&&near(x,y,225,318,37)){command(2);return true;}
 if(g.collecting()&&x>=466&&x<=668&&y>=351&&y<=460){
 int slot=y>=410?0:1;
 if(choices[slot]!=0&&pickFinger==-1){pickFinger=id;pickKey=choices[slot];pickSlot=slot;return true;}}
 if(g.rule==2&&near(x,y,750,438,37)){inputAction(1);return true;}
 if(g.rule<2&&near(x,y,750,355,37)){g.throwId++;return true;}
 if(g.rule<2&&near(x,y,750,438,37)){if(g.collecting())inputAction(1);else{armory=true;release();}return true;}
 if(x<500)L=id;else R=id;}
 if(a==1||a==6){
 if(id==pickFinger){pickFinger=-1;int top=410-59*pickSlot;
 if(!stats&&g.winner<0&&x>=466&&x<=668&&y>=top&&y<=top+50&&choices[pickSlot]==pickKey){
 synchronized(g){g.target=pickKey;inputAction(2);}}
 return true;}
 if(id==L){L=-1;lx=ly=g.move=g.lift=0;}if(id==R){R=-1;rx=ry=0;g.firing=false;}return true;}
 for(int i=0;i<e.getPointerCount();i++){int k=e.getPointerId(i);if(k!=L&&k!=R)continue;
 float u=(e.getX(i)-ox)/scale-(k==L?106:894),v=(e.getY(i)-oy)/scale-395,h=(float)hypot(u,v),z=max(1,h/42);
 if(k==L){lx=u/z;ly=v/z;g.move=max(-1,min(1,lx/42));g.lift=max(-1,min(1,-ly/42));}
 else{rx=u/z;ry=v/z;if(h>6)g.aim=(float)atan2(v,u);boolean fire=!scoped||h>22;if(fire&&!g.firing)g.taps++;g.firing=fire;}}
 return true;}
 }
}
