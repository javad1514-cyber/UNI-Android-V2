package com.unicut.app;
import android.content.Intent;
import android.app.*;import android.os.*;import android.graphics.Color;import android.view.*;import android.widget.*;import android.database.Cursor;import android.text.InputType;import java.util.*;
public class MainActivity extends Activity {
 EditText sw,sh,n,kerf,margin,rows; TextView output; UniDb db; String lastResult=""; String pendingCsv=""; static final int REQ_CSV=704; int blue=Color.rgb(26,105,180);
 TextView txt(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.rgb(22,43,70));t.setTextSize(16);t.setPadding(0,9,0,4);return t;}
 EditText textField(String s){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(s);e.setInputType(InputType.TYPE_CLASS_TEXT);return e;}
 EditText field(String s,String v){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(s);e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);if(v!=null)e.setText(v);return e;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));return b;}
 public void onCreate(Bundle b){super.onCreate(b);db=new UniDb(this);ScrollView sc=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setPadding(20,16,20,24);l.setOrientation(1);l.setBackgroundColor(Color.rgb(242,247,252));sc.addView(l);
 TextView title=txt("UNI | مدیریت برش و انبار");title.setTextSize(25);title.setTextColor(blue);l.addView(title);l.addView(txt("نسخه UNI ۰٫۶ | بهینه‌ساز چیدمان آزاد ورق و شاخه"));
 l.addView(txt("عرض ورق (میلی‌متر)"));sw=field("4200","4200");l.addView(sw);l.addView(txt("ارتفاع ورق"));sh=field("2100","2100");l.addView(sh);l.addView(txt("حداکثر تعداد ورق"));n=field("10","10");l.addView(n);l.addView(txt("ضخامت تیغ"));kerf=field("4","4");l.addView(kerf);l.addView(txt("حاشیه"));margin=field("10","10");l.addView(margin);
 l.addView(txt("قطعات؛ هر خط: نام,عرض,ارتفاع,تعداد,چرخش(1/0)"));rows=new EditText(this);rows.setMinLines(5);rows.setGravity(Gravity.TOP);rows.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);rows.setText("A,600,400,4,1\nB,800,300,2,1\nC,450,350,3,1");l.addView(rows);
 l.addView(txt("روش محاسبه: چیدمان آزاد مستطیلی (MaxRects)"));
 Button a=btn("محاسبه چیدمان ورق");l.addView(a);Button bb=btn("محاسبه برش شاخه ۶ متری");l.addView(bb);Button so=btn("ذخیره سفارش");l.addView(so);Button st=btn("ثبت ورق یا باقیمانده در انبار");l.addView(st);Button vs=btn("مشاهده انبار");l.addView(vs);Button vo=btn("مشاهده سفارش‌ها");l.addView(vo);Button use=btn("مصرف موجودی و ثبت باقیمانده");l.addView(use);Button edit=btn("ویرایش موجودی");l.addView(edit);Button export=btn("تهیه خروجی پشتیبان CSV");l.addView(export);output=txt("نتیجه اینجا نمایش داده می‌شود");l.addView(output);
 a.setOnClickListener(v->sheet());bb.setOnClickListener(v->bar());so.setOnClickListener(v->saveOrder());st.setOnClickListener(v->stockDialog());vs.setOnClickListener(v->showStock());vo.setOnClickListener(v->showOrders());use.setOnClickListener(v->consumeDialog());edit.setOnClickListener(v->editStockDialog());export.setOnClickListener(v->exportCsv());setContentView(sc);}
 int val(EditText e){return Integer.parseInt(e.getText().toString().trim());}
 void sheet(){try{List<CutEngine.Part> ps=new ArrayList<>();for(String line:rows.getText().toString().split("\n")){if(line.trim().isEmpty())continue;String[] a=line.trim().split(",");if(a.length<5)throw new IllegalArgumentException("فرمت هر سطر: نام,عرض,ارتفاع,تعداد,چرخش(1 یا 0)");ps.add(new CutEngine.Part(a[0].trim(),Integer.parseInt(a[1].trim()),Integer.parseInt(a[2].trim()),Integer.parseInt(a[3].trim()),a[4].trim().equals("1")));}List<CutEngine.Sheet> ss=CutEngine.sheets(val(sw),val(sh),val(n),val(kerf),val(margin),ps,true);StringBuilder z=new StringBuilder("روش: چیدمان آزاد MaxRects\nورق مصرفی: "+ss.size()+"\n");for(int i=0;i<ss.size();i++){z.append("\nورق ").append(i+1).append(" | راندمان ").append(String.format(Locale.US,"%.1f",ss.get(i).utilization())).append("%\n");for(CutEngine.Placement pp:ss.get(i).placements)z.append(pp.id).append(" | X ").append(pp.x).append(" Y ").append(pp.y).append(" | ").append(pp.w).append("×").append(pp.h).append(pp.rotated?" | چرخیده":"").append("\n");}lastResult=z.toString();output.setText(lastResult);}catch(Exception e){output.setText("خطا: "+e.getMessage());}}
 void bar(){try{List<CutEngine.BarPart> ps=new ArrayList<>();for(String line:rows.getText().toString().split("\n")){if(line.trim().isEmpty())continue;String[] a=line.trim().split(",");if(a.length>=4)ps.add(new CutEngine.BarPart(a[0].trim(),Integer.parseInt(a[2].trim()),Integer.parseInt(a[3].trim())));}List<CutEngine.Bar> bs=CutEngine.bars(6000,val(kerf),ps);StringBuilder z=new StringBuilder("شاخه مصرفی: "+bs.size()+"\n");for(int i=0;i<bs.size();i++)z.append("شاخه ").append(i+1).append(" | قطعات ").append(bs.get(i).ids).append(" | باقیمانده ").append(bs.get(i).waste).append(" mm\n");lastResult=z.toString();output.setText(lastResult);}catch(Exception e){output.setText("خطا: "+e.getMessage());}}
 void saveOrder(){if(lastResult.isEmpty()){toast("ابتدا محاسبه انجام دهید");return;}EditText title=new EditText(this);title.setHint("نام سفارش یا مشتری");new AlertDialog.Builder(this).setTitle("ذخیره سفارش").setView(title).setPositiveButton("ذخیره",(d,w)->{try{db.saveOrder(title.getText().toString().trim().isEmpty()?"سفارش بدون نام":title.getText().toString().trim(),"MDF",val(sw),val(sh),val(n),val(kerf),val(margin),rows.getText().toString(),lastResult);toast("سفارش ذخیره شد");}catch(Exception e){toast(e.getMessage());}}).setNegativeButton("انصراف",null).show();}
 void stockDialog(){
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);
  EditText mat=textField("جنس (MDF/نئوپان/شیشه/سنگ)");mat.setText("MDF");
  EditText label=textField("کد ورق");
  EditText w=field("عرض","2800");EditText h=field("ارتفاع","2070");
  EditText q=field("تعداد","1");EditText price=field("قیمت هر ورق","0");
  box.addView(mat);box.addView(label);box.addView(w);box.addView(h);box.addView(q);box.addView(price);
  CheckBox rem=new CheckBox(this);rem.setText("باقیمانده ورق");box.addView(rem);
  new AlertDialog.Builder(this).setTitle("ثبت موجودی").setView(box).setPositiveButton("ثبت",(d,x)->{
   try{db.addStock(mat.getText().toString(),label.getText().toString(),val(w),val(h),val(q),Double.parseDouble(price.getText().toString()),rem.isChecked());toast("موجودی ثبت شد");}
   catch(Exception e){toast("اطلاعات نامعتبر: "+e.getMessage());}
  }).setNegativeButton("لغو",null).show();
 }
 void showStock(){Cursor c=db.stock();StringBuilder s=new StringBuilder();ArrayList<Long> ids=new ArrayList<>();while(c.moveToNext()){ids.add(c.getLong(0));s.append("#").append(c.getLong(0)).append(" | ").append(c.getString(1)).append(" | ").append(c.getString(2)).append(" | ").append(c.getInt(3)).append("×").append(c.getInt(4)).append(" | تعداد ").append(c.getInt(5)).append(" | قیمت ").append(c.getDouble(6)).append(c.getInt(7)==1?" | باقیمانده":" | اصلی").append("\n");}c.close();if(s.length()==0)s.append("انبار خالی است");new AlertDialog.Builder(this).setTitle("انبار").setMessage(s.toString()).setPositiveButton("بستن",null).setNeutralButton("حذف اولین مورد",(d,w)->{if(ids.size()>0){db.deleteStock(ids.get(0));showStock();}}).show();}

 void consumeDialog(){
  Cursor c=db.stock();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
  while(c.moveToNext()){ids.add(c.getLong(0));labels.add("#"+c.getLong(0)+" "+c.getString(1)+" "+c.getInt(3)+"×"+c.getInt(4)+" موجودی:"+c.getInt(5));}c.close();
  if(ids.isEmpty()){toast("انبار خالی است");return;}
  Spinner pick=new Spinner(this);pick.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);box.addView(pick);
  EditText used=field("تعداد مصرف","1"),rw=field("عرض باقیمانده (۰=ندارد)","0"),rh=field("ارتفاع باقیمانده (۰=ندارد)","0");box.addView(used);box.addView(rw);box.addView(rh);
  new AlertDialog.Builder(this).setTitle("مصرف موجودی و ثبت باقیمانده").setView(box).setPositiveButton("تأیید مصرف",(d,w)->{try{long id=ids.get(pick.getSelectedItemPosition());int q=val(used),a=val(rw),b=val(rh);double cost=db.estimateStockCost(id,q);db.consumeStock(id,q,a,b);toast("مصرف ثبت شد. هزینه برآوردی مواد: "+cost);}catch(Exception e){toast("خطا: "+e.getMessage());}}).setNegativeButton("انصراف",null).show();
 }
 void editStockDialog(){
  Cursor c=db.stock();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();ArrayList<String[]> data=new ArrayList<>();
  while(c.moveToNext()){ids.add(c.getLong(0));labels.add("#"+c.getLong(0)+" "+c.getString(1)+" "+c.getInt(3)+"×"+c.getInt(4));data.add(new String[]{c.getString(1),c.getString(2),""+c.getInt(3),""+c.getInt(4),""+c.getInt(5),""+c.getDouble(6),""+c.getInt(7)});}c.close();
  if(ids.isEmpty()){toast("انبار خالی است");return;}Spinner pick=new Spinner(this);pick.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);box.addView(pick);
  EditText mat=textField("جنس"),label=textField("کد"),w=field("عرض",""),h=field("ارتفاع",""),q=field("تعداد",""),price=field("قیمت","");CheckBox rem=new CheckBox(this);rem.setText("باقیمانده");
  box.addView(mat);box.addView(label);box.addView(w);box.addView(h);box.addView(q);box.addView(price);box.addView(rem);
  pick.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){String[] a=data.get(pos);mat.setText(a[0]);label.setText(a[1]);w.setText(a[2]);h.setText(a[3]);q.setText(a[4]);price.setText(a[5]);rem.setChecked(a[6].equals("1"));}});
  new AlertDialog.Builder(this).setTitle("ویرایش موجودی").setView(box).setPositiveButton("ذخیره",(d,x)->{try{db.updateStock(ids.get(pick.getSelectedItemPosition()),mat.getText().toString(),label.getText().toString(),val(w),val(h),val(q),Double.parseDouble(price.getText().toString()),rem.isChecked());toast("موجودی ویرایش شد");}catch(Exception e){toast("خطا: "+e.getMessage());}}).setNegativeButton("لغو",null).show();
 }
 void exportCsv(){
  StringBuilder out=new StringBuilder("\\uFEFFUNI BACKUP CSV\n[STOCK]\nID,Material,Label,Width,Height,Quantity,UnitPrice,IsRemnant\n");
  Cursor c=db.allStockForExport();while(c.moveToNext()){for(int i=0;i<8;i++){if(i>0)out.append(',');out.append(csv(c.getString(i)));}out.append('\n');}c.close();
  out.append("[ORDERS]\nID,Title,Material,SheetW,SheetH,SheetCount,Kerf,Margin,Parts,Result,CreatedAt\n");
  c=db.allOrdersForExport();while(c.moveToNext()){for(int i=0;i<11;i++){if(i>0)out.append(',');out.append(csv(c.getString(i)));}out.append('\n');}c.close();
  pendingCsv=out.toString();Intent create=new Intent(Intent.ACTION_CREATE_DOCUMENT);create.addCategory(Intent.CATEGORY_OPENABLE);create.setType("text/csv");create.putExtra(Intent.EXTRA_TITLE,"UNI_Backup.csv");startActivityForResult(create,REQ_CSV);
 }
 String csv(String s){if(s==null)return "";return "\""+s.replace("\"","\"\"")+"\"";}
 void showOrders(){Cursor c=db.orders();StringBuilder s=new StringBuilder();ArrayList<Long> ids=new ArrayList<>();while(c.moveToNext()){ids.add(c.getLong(0));s.append("#").append(c.getLong(0)).append(" | ").append(c.getString(1)).append(" | ").append(c.getString(2)).append(" | ورق: ").append(c.getInt(3)).append("\n");}c.close();if(ids.size()==0)s.append("سفارشی ذخیره نشده");new AlertDialog.Builder(this).setTitle("سفارش‌ها").setMessage(s.toString()).setPositiveButton("بستن",null).setNeutralButton("نمایش اولین سفارش",(d,w)->{if(ids.size()>0)detail(ids.get(0));}).show();}
 void detail(long id){Cursor c=db.order(id);if(c.moveToFirst()){String s="عنوان: "+c.getString(0)+"\nجنس: "+c.getString(1)+"\nابعاد: "+c.getInt(2)+"×"+c.getInt(3)+"\nقطعات:\n"+c.getString(7)+"\nنتیجه:\n"+c.getString(8);new AlertDialog.Builder(this).setTitle("جزئیات سفارش").setMessage(s).setPositiveButton("بستن",null).show();}c.close();}
 protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==REQ_CSV&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){try{java.io.OutputStream os=getContentResolver().openOutputStream(data.getData());os.write(pendingCsv.getBytes("UTF-8"));os.close();toast("فایل پشتیبان CSV ذخیره شد");}catch(Exception e){toast("خطا در ذخیره فایل: "+e.getMessage());}}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
