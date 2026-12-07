package b4a.example;


import anywheresoftware.b4a.B4AMenuItem;
import android.app.Activity;
import android.os.Bundle;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.B4AActivity;
import anywheresoftware.b4a.ObjectWrapper;
import anywheresoftware.b4a.objects.ActivityWrapper;
import java.lang.reflect.InvocationTargetException;
import anywheresoftware.b4a.B4AUncaughtException;
import anywheresoftware.b4a.debug.*;
import java.lang.ref.WeakReference;

public class main extends Activity implements B4AActivity{
	public static main mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = true;
	public static final boolean includeTitle = true;
    public static WeakReference<Activity> previousOne;
    public static boolean dontPause;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.example", "b4a.example.main");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (main).");
				p.finish();
			}
		}
        processBA.setActivityPaused(true);
        processBA.runHook("oncreate", this, null);
		if (!includeTitle) {
        	this.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        }
        if (fullScreen) {
        	getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,   
        			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
		
        processBA.sharedProcessBA.activityBA = null;
		layout = new BALayout(this);
		setContentView(layout);
		afterFirstLayout = false;
        WaitForLayout wl = new WaitForLayout();
        if (anywheresoftware.b4a.objects.ServiceHelper.StarterHelper.startFromActivity(this, processBA, wl, false))
		    BA.handler.postDelayed(wl, 5);

	}
	static class WaitForLayout implements Runnable {
		public void run() {
			if (afterFirstLayout)
				return;
			if (mostCurrent == null)
				return;
            
			if (mostCurrent.layout.getWidth() == 0) {
				BA.handler.postDelayed(this, 5);
				return;
			}
			mostCurrent.layout.getLayoutParams().height = mostCurrent.layout.getHeight();
			mostCurrent.layout.getLayoutParams().width = mostCurrent.layout.getWidth();
			afterFirstLayout = true;
			mostCurrent.afterFirstLayout();
		}
	}
	private void afterFirstLayout() {
        if (this != mostCurrent)
			return;
		activityBA = new BA(this, layout, processBA, "b4a.example", "b4a.example.main");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.example.main", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (main) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (main) Resume **");
        processBA.raiseEvent(null, "activity_resume");
        if (android.os.Build.VERSION.SDK_INT >= 11) {
			try {
				android.app.Activity.class.getMethod("invalidateOptionsMenu").invoke(this,(Object[]) null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
	public void addMenuItem(B4AMenuItem item) {
		if (menuItems == null)
			menuItems = new java.util.ArrayList<B4AMenuItem>();
		menuItems.add(item);
	}
	@Override
	public boolean onCreateOptionsMenu(android.view.Menu menu) {
		super.onCreateOptionsMenu(menu);
        try {
            if (processBA.subExists("activity_actionbarhomeclick")) {
                Class.forName("android.app.ActionBar").getMethod("setHomeButtonEnabled", boolean.class).invoke(
                    getClass().getMethod("getActionBar").invoke(this), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (processBA.runHook("oncreateoptionsmenu", this, new Object[] {menu}))
            return true;
		if (menuItems == null)
			return false;
		for (B4AMenuItem bmi : menuItems) {
			android.view.MenuItem mi = menu.add(bmi.title);
			if (bmi.drawable != null)
				mi.setIcon(bmi.drawable);
            if (android.os.Build.VERSION.SDK_INT >= 11) {
				try {
                    if (bmi.addToBar) {
				        android.view.MenuItem.class.getMethod("setShowAsAction", int.class).invoke(mi, 1);
                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			mi.setOnMenuItemClickListener(new B4AMenuItemsClickListener(bmi.eventName.toLowerCase(BA.cul)));
		}
        
		return true;
	}   
 @Override
 public boolean onOptionsItemSelected(android.view.MenuItem item) {
    if (item.getItemId() == 16908332) {
        processBA.raiseEvent(null, "activity_actionbarhomeclick");
        return true;
    }
    else
        return super.onOptionsItemSelected(item); 
}
@Override
 public boolean onPrepareOptionsMenu(android.view.Menu menu) {
    super.onPrepareOptionsMenu(menu);
    processBA.runHook("onprepareoptionsmenu", this, new Object[] {menu});
    return true;
    
 }
 protected void onStart() {
    super.onStart();
    processBA.runHook("onstart", this, null);
}
 protected void onStop() {
    super.onStop();
    processBA.runHook("onstop", this, null);
}
    public void onWindowFocusChanged(boolean hasFocus) {
       super.onWindowFocusChanged(hasFocus);
       if (processBA.subExists("activity_windowfocuschanged"))
           processBA.raiseEvent2(null, true, "activity_windowfocuschanged", false, hasFocus);
    }
	private class B4AMenuItemsClickListener implements android.view.MenuItem.OnMenuItemClickListener {
		private final String eventName;
		public B4AMenuItemsClickListener(String eventName) {
			this.eventName = eventName;
		}
		public boolean onMenuItemClick(android.view.MenuItem item) {
			processBA.raiseEventFromUI(item.getTitle(), eventName + "_click");
			return true;
		}
	}
    public static Class<?> getObject() {
		return main.class;
	}
    private Boolean onKeySubExist = null;
    private Boolean onKeyUpSubExist = null;
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeydown", this, new Object[] {keyCode, event}))
            return true;
		if (onKeySubExist == null)
			onKeySubExist = processBA.subExists("activity_keypress");
		if (onKeySubExist) {
			if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK &&
					android.os.Build.VERSION.SDK_INT >= 18) {
				HandleKeyDelayed hk = new HandleKeyDelayed();
				hk.kc = keyCode;
				BA.handler.post(hk);
				return true;
			}
			else {
				boolean res = new HandleKeyDelayed().runDirectly(keyCode);
				if (res)
					return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	private class HandleKeyDelayed implements Runnable {
		int kc;
		public void run() {
			runDirectly(kc);
		}
		public boolean runDirectly(int keyCode) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keypress", false, keyCode);
			if (res == null || res == true) {
                return true;
            }
            else if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK) {
				finish();
				return true;
			}
            return false;
		}
		
	}
    @Override
	public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeyup", this, new Object[] {keyCode, event}))
            return true;
		if (onKeyUpSubExist == null)
			onKeyUpSubExist = processBA.subExists("activity_keyup");
		if (onKeyUpSubExist) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keyup", false, keyCode);
			if (res == null || res == true)
				return true;
		}
		return super.onKeyUp(keyCode, event);
	}
	@Override
	public void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
		this.setIntent(intent);
        processBA.runHook("onnewintent", this, new Object[] {intent});
	}
    @Override 
	public void onPause() {
		super.onPause();
        if (_activity == null)
            return;
        if (this != mostCurrent)
			return;
		anywheresoftware.b4a.Msgbox.dismiss(true);
        if (!dontPause)
            BA.LogInfo("** Activity (main) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (main) Pause event (activity is not paused). **");
        if (mostCurrent != null)
            processBA.raiseEvent2(_activity, true, "activity_pause", false, activityBA.activity.isFinishing());		
        if (!dontPause) {
            processBA.setActivityPaused(true);
            mostCurrent = null;
        }

        if (!activityBA.activity.isFinishing())
			previousOne = new WeakReference<Activity>(this);
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        processBA.runHook("onpause", this, null);
	}

	@Override
	public void onDestroy() {
        super.onDestroy();
		previousOne = null;
        processBA.runHook("ondestroy", this, null);
	}
    @Override 
	public void onResume() {
		super.onResume();
        mostCurrent = this;
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (activityBA != null) { //will be null during activity create (which waits for AfterLayout).
        	ResumeMessage rm = new ResumeMessage(mostCurrent);
        	BA.handler.post(rm);
        }
        processBA.runHook("onresume", this, null);
	}
    private static class ResumeMessage implements Runnable {
    	private final WeakReference<Activity> activity;
    	public ResumeMessage(Activity activity) {
    		this.activity = new WeakReference<Activity>(activity);
    	}
		public void run() {
            main mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (main) Resume **");
            if (mc != mostCurrent)
                return;
		    processBA.raiseEvent(mc._activity, "activity_resume", (Object[])null);
		}
    }
	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	      android.content.Intent data) {
		processBA.onActivityResult(requestCode, resultCode, data);
        processBA.runHook("onactivityresult", this, new Object[] {requestCode, resultCode});
	}
	private static void initializeGlobals() {
		processBA.raiseEvent2(null, true, "globals", false, (Object[])null);
	}
    public void onRequestPermissionsResult(int requestCode,
        String permissions[], int[] grantResults) {
        for (int i = 0;i < permissions.length;i++) {
            Object[] o = new Object[] {permissions[i], grantResults[i] == 0};
            processBA.raiseEventFromDifferentThread(null,null, 0, "activity_permissionresult", true, o);
        }
            
    }

public anywheresoftware.b4a.keywords.Common __c = null;
public static anywheresoftware.b4a.objects.collections.Map _svmmodel = null;
public static anywheresoftware.b4a.objects.collections.List _supportvectors = null;
public static anywheresoftware.b4a.objects.collections.List _dual = null;
public static anywheresoftware.b4a.objects.collections.List _intercepts = null;
public static anywheresoftware.b4a.objects.collections.List _classes = null;
public static anywheresoftware.b4a.objects.collections.List _nsupport = null;
public static anywheresoftware.b4a.objects.collections.List _numericmean = null;
public static anywheresoftware.b4a.objects.collections.List _numericscale = null;
public static anywheresoftware.b4a.objects.collections.List _categories = null;
public static anywheresoftware.b4a.objects.collections.List _backgroundrows = null;
public static anywheresoftware.b4a.objects.collections.List _pairweights = null;
public static anywheresoftware.b4a.objects.collections.List _pairbias = null;
public static int[] _pairclassi = null;
public static int[] _pairclassj = null;
public static int _shapcoalitioncount = 0;
public anywheresoftware.b4a.objects.ScrollViewWrapper _mainscrollview = null;
public anywheresoftware.b4a.objects.PanelWrapper _mainpanel = null;
public anywheresoftware.b4a.objects.collections.Map _selected = null;
public anywheresoftware.b4a.objects.collections.Map _radiogroups = null;
public anywheresoftware.b4a.objects.collections.Map _sliderlabels = null;
public anywheresoftware.b4a.objects.PanelWrapper _resultpanel = null;
public anywheresoftware.b4a.objects.LabelWrapper _resulttitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultscore = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultbase = null;
public anywheresoftware.b4a.objects.LabelWrapper _resultshap = null;
public anywheresoftware.b4a.objects.PanelWrapper _shappanel = null;
public anywheresoftware.b4a.objects.ButtonWrapper _predictbutton = null;
public static int _currenttop = 0;
public static int _pagewidth = 0;
public static int _backgroundcount = 0;
public b4a.example.starter _starter = null;

public static boolean isAnyActivityVisible() {
    boolean vis = false;
vis = vis | (main.mostCurrent != null);
return vis;}
public static String  _activity_create(boolean _firsttime) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _note = null;
 //BA.debugLineNum = 84;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 86;BA.debugLine="Activity.Color = Colors.RGB(245, 247, 250)";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (245),(int) (247),(int) (250)));
 //BA.debugLineNum = 87;BA.debugLine="Activity.Title = \"Obesity Prediction and Explanat";
mostCurrent._activity.setTitle(BA.ObjectToCharSequence("Obesity Prediction and Explanation"));
 //BA.debugLineNum = 93;BA.debugLine="LoadSVMModel";
_loadsvmmodel();
 //BA.debugLineNum = 95;BA.debugLine="If SVMModel.IsInitialized = False Then";
if (_svmmodel.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 96;BA.debugLine="ToastMessageShow(\"SVM model loading failed.\", Tr";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("SVM model loading failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 97;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 104;BA.debugLine="LoadKernelBackground";
_loadkernelbackground();
 //BA.debugLineNum = 106;BA.debugLine="If BackgroundRows.IsInitialized = False Then";
if (_backgroundrows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 107;BA.debugLine="ToastMessageShow(\"Background loading failed.\", T";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Background loading failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 108;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 111;BA.debugLine="If BackgroundRows.Size = 0 Then";
if (_backgroundrows.getSize()==0) { 
 //BA.debugLineNum = 112;BA.debugLine="ToastMessageShow(\"Background dataset is empty.\",";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Background dataset is empty."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 113;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 120;BA.debugLine="PrepareSVMKernelWeights";
_preparesvmkernelweights();
 //BA.debugLineNum = 122;BA.debugLine="If PairWeights.IsInitialized = False Then";
if (_pairweights.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 123;BA.debugLine="ToastMessageShow(\"SVM initialization failed.\", T";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("SVM initialization failed."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 124;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 127;BA.debugLine="If PairWeights.Size <> 21 Then";
if (_pairweights.getSize()!=21) { 
 //BA.debugLineNum = 128;BA.debugLine="ToastMessageShow(\"Invalid SVM pairwise coefficie";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Invalid SVM pairwise coefficients."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 129;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 136;BA.debugLine="Selected.Initialize";
mostCurrent._selected.Initialize();
 //BA.debugLineNum = 137;BA.debugLine="RadioGroups.Initialize";
mostCurrent._radiogroups.Initialize();
 //BA.debugLineNum = 138;BA.debugLine="SliderLabels.Initialize";
mostCurrent._sliderlabels.Initialize();
 //BA.debugLineNum = 140;BA.debugLine="PageWidth = 100%x";
_pagewidth = anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA);
 //BA.debugLineNum = 146;BA.debugLine="MainScrollView.Initialize(100%y)";
mostCurrent._mainscrollview.Initialize(mostCurrent.activityBA,anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 148;BA.debugLine="Activity.AddView(MainScrollView, _         0, 0,";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._mainscrollview.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 151;BA.debugLine="MainPanel.Initialize(\"\")";
mostCurrent._mainpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 153;BA.debugLine="MainPanel.Color = Colors.RGB(245, 247, 250)";
mostCurrent._mainpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (245),(int) (247),(int) (250)));
 //BA.debugLineNum = 155;BA.debugLine="MainScrollView.Panel.AddView(MainPanel, _";
mostCurrent._mainscrollview.getPanel().AddView((android.view.View)(mostCurrent._mainpanel.getObject()),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.PerXToCurrent((float) (100),mostCurrent.activityBA),anywheresoftware.b4a.keywords.Common.PerYToCurrent((float) (100),mostCurrent.activityBA));
 //BA.debugLineNum = 158;BA.debugLine="CurrentTop = 15dip";
_currenttop = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15));
 //BA.debugLineNum = 160;BA.debugLine="AddHeader";
_addheader();
 //BA.debugLineNum = 166;BA.debugLine="AddRadioGroup(\"Gender\", _         \"Gender\", _";
_addradiogroup("Gender","Gender",new String[]{"Female","Male"},"Female");
 //BA.debugLineNum = 171;BA.debugLine="AddRadioGroup(\"family_history_with_overweight\", _";
_addradiogroup("family_history_with_overweight","Family history of overweight",new String[]{"no","yes"},"yes");
 //BA.debugLineNum = 176;BA.debugLine="AddRadioGroup(\"FAVC\", _         \"Frequent consump";
_addradiogroup("FAVC","Frequent consumption of high-calorie food",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 181;BA.debugLine="AddRadioGroup(\"CAEC\", _         \"Consumption of f";
_addradiogroup("CAEC","Consumption of food between meals",new String[]{"no","Sometimes","Frequently","Always"},"Sometimes");
 //BA.debugLineNum = 186;BA.debugLine="AddRadioGroup(\"SMOKE\", _         \"Smoking\", _";
_addradiogroup("SMOKE","Smoking",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 191;BA.debugLine="AddRadioGroup(\"SCC\", _         \"Calories monitori";
_addradiogroup("SCC","Calories monitoring",new String[]{"no","yes"},"no");
 //BA.debugLineNum = 196;BA.debugLine="AddRadioGroup(\"CALC\", _         \"Alcohol consumpt";
_addradiogroup("CALC","Alcohol consumption",new String[]{"no","Sometimes","Frequently","Always"},"Sometimes");
 //BA.debugLineNum = 201;BA.debugLine="AddRadioGroup(\"MTRANS\", _         \"Transportation";
_addradiogroup("MTRANS","Transportation method",new String[]{"Automobile","Bike","Motorbike","Public_Transportation","Walking"},"Public_Transportation");
 //BA.debugLineNum = 211;BA.debugLine="AddSlider(\"Age\", _         \"Age (years)\", 14, 61,";
_addslider("Age","Age (years)",(int) (14),(int) (61),(int) (21),(int) (0),(int) (0));
 //BA.debugLineNum = 214;BA.debugLine="AddSlider(\"Height\", _         \"Height (cm)\", 145,";
_addslider("Height","Height (cm)",(int) (145),(int) (198),(int) (162),(int) (0),(int) (0));
 //BA.debugLineNum = 217;BA.debugLine="AddSlider(\"Weight\", _         \"Weight (kg)\", 39,";
_addslider("Weight","Weight (kg)",(int) (39),(int) (173),(int) (64),(int) (0),(int) (0));
 //BA.debugLineNum = 220;BA.debugLine="AddSlider(\"FCVC\", _         \"Vegetable consumptio";
_addslider("FCVC","Vegetable consumption",(int) (10),(int) (30),(int) (20),(int) (1),(int) (1));
 //BA.debugLineNum = 223;BA.debugLine="AddSlider(\"NCP\", _         \"Number of main meals\"";
_addslider("NCP","Number of main meals",(int) (10),(int) (40),(int) (30),(int) (1),(int) (1));
 //BA.debugLineNum = 226;BA.debugLine="AddSlider(\"CH2O\", _         \"Daily water consumpt";
_addslider("CH2O","Daily water consumption",(int) (10),(int) (30),(int) (20),(int) (1),(int) (1));
 //BA.debugLineNum = 229;BA.debugLine="AddSlider(\"FAF\", _         \"Physical activity\", 0";
_addslider("FAF","Physical activity",(int) (0),(int) (30),(int) (10),(int) (1),(int) (1));
 //BA.debugLineNum = 232;BA.debugLine="AddSlider(\"TUE\", _         \"Technology usage\", 0,";
_addslider("TUE","Technology usage",(int) (0),(int) (20),(int) (0),(int) (1),(int) (1));
 //BA.debugLineNum = 239;BA.debugLine="PredictButton.Initialize(\"PredictButton\")";
mostCurrent._predictbutton.Initialize(mostCurrent.activityBA,"PredictButton");
 //BA.debugLineNum = 241;BA.debugLine="PredictButton.Text = \"PREDICT & EXPLAIN\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("PREDICT & EXPLAIN"));
 //BA.debugLineNum = 242;BA.debugLine="PredictButton.TextSize = 17";
mostCurrent._predictbutton.setTextSize((float) (17));
 //BA.debugLineNum = 243;BA.debugLine="PredictButton.TextColor = Colors.White";
mostCurrent._predictbutton.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 244;BA.debugLine="PredictButton.Color = Colors.RGB(25, 105, 190)";
mostCurrent._predictbutton.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (105),(int) (190)));
 //BA.debugLineNum = 246;BA.debugLine="MainPanel.AddView(PredictButton, _         20dip,";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._predictbutton.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (55)));
 //BA.debugLineNum = 250;BA.debugLine="CurrentTop = CurrentTop + 80dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)));
 //BA.debugLineNum = 256;BA.debugLine="ResultPanel.Initialize(\"\")";
mostCurrent._resultpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 257;BA.debugLine="ResultPanel.Color = Colors.White";
mostCurrent._resultpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 259;BA.debugLine="MainPanel.AddView(ResultPanel, _         15dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultpanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (210)));
 //BA.debugLineNum = 263;BA.debugLine="ResultTitle.Initialize(\"\")";
mostCurrent._resulttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 265;BA.debugLine="ResultTitle.Text = \"Prediction result\"";
mostCurrent._resulttitle.setText(BA.ObjectToCharSequence("Prediction result"));
 //BA.debugLineNum = 266;BA.debugLine="ResultTitle.TextSize = 17";
mostCurrent._resulttitle.setTextSize((float) (17));
 //BA.debugLineNum = 267;BA.debugLine="ResultTitle.TextColor = Colors.RGB(30, 60, 100)";
mostCurrent._resulttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (60),(int) (100)));
 //BA.debugLineNum = 269;BA.debugLine="MainPanel.AddView(ResultTitle, _         27dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resulttitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 273;BA.debugLine="ResultScore.Initialize(\"\")";
mostCurrent._resultscore.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 275;BA.debugLine="ResultScore.TextSize = 14";
mostCurrent._resultscore.setTextSize((float) (14));
 //BA.debugLineNum = 276;BA.debugLine="ResultScore.TextColor = Colors.Black";
mostCurrent._resultscore.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Black);
 //BA.debugLineNum = 278;BA.debugLine="MainPanel.AddView(ResultScore, _         27dip, C";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultscore.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (52))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 282;BA.debugLine="ResultBase.Initialize(\"\")";
mostCurrent._resultbase.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 284;BA.debugLine="ResultBase.TextSize = 14";
mostCurrent._resultbase.setTextSize((float) (14));
 //BA.debugLineNum = 285;BA.debugLine="ResultBase.TextColor = Colors.DarkGray";
mostCurrent._resultbase.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 287;BA.debugLine="MainPanel.AddView(ResultBase, _         27dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultbase.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (85))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 291;BA.debugLine="ResultSHAP.Initialize(\"\")";
mostCurrent._resultshap.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 293;BA.debugLine="ResultSHAP.TextSize = 14";
mostCurrent._resultshap.setTextSize((float) (14));
 //BA.debugLineNum = 294;BA.debugLine="ResultSHAP.TextColor = Colors.DarkGray";
mostCurrent._resultshap.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 296;BA.debugLine="MainPanel.AddView(ResultSHAP, _         27dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._resultshap.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (118))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 300;BA.debugLine="Dim Note As Label";
_note = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 301;BA.debugLine="Note.Initialize(\"\")";
_note.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 303;BA.debugLine="Note.Text = \"Voting score is not a probability.\"";
_note.setText(BA.ObjectToCharSequence("Voting score is not a probability."));
 //BA.debugLineNum = 304;BA.debugLine="Note.TextSize = 11";
_note.setTextSize((float) (11));
 //BA.debugLineNum = 305;BA.debugLine="Note.TextColor = Colors.Gray";
_note.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 307;BA.debugLine="MainPanel.AddView(Note, _         27dip, CurrentT";
mostCurrent._mainpanel.AddView((android.view.View)(_note.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)),(int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (155))),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 311;BA.debugLine="ResultPanel.Visible = False";
mostCurrent._resultpanel.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 313;BA.debugLine="CurrentTop = CurrentTop + 230dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (230)));
 //BA.debugLineNum = 319;BA.debugLine="SHAPPanel.Initialize(\"\")";
mostCurrent._shappanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 321;BA.debugLine="SHAPPanel.Color = Colors.White";
mostCurrent._shappanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 323;BA.debugLine="MainPanel.AddView(SHAPPanel, _         15dip, Cur";
mostCurrent._mainpanel.AddView((android.view.View)(mostCurrent._shappanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)));
 //BA.debugLineNum = 327;BA.debugLine="SHAPPanel.Visible = False";
mostCurrent._shappanel.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 329;BA.debugLine="MainPanel.Height = CurrentTop + 30dip";
mostCurrent._mainpanel.setHeight((int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))));
 //BA.debugLineNum = 331;BA.debugLine="MainScrollView.Panel.Height = MainPanel.Height";
mostCurrent._mainscrollview.getPanel().setHeight(mostCurrent._mainpanel.getHeight());
 //BA.debugLineNum = 333;BA.debugLine="End Sub";
return "";
}
public static String  _addheader() throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.LabelWrapper _info = null;
 //BA.debugLineNum = 1659;BA.debugLine="Sub AddHeader";
 //BA.debugLineNum = 1661;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1663;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1665;BA.debugLine="L.Text = \"OBESITY LEVEL PREDICTION\"";
_l.setText(BA.ObjectToCharSequence("OBESITY LEVEL PREDICTION"));
 //BA.debugLineNum = 1667;BA.debugLine="L.TextSize = 20";
_l.setTextSize((float) (20));
 //BA.debugLineNum = 1669;BA.debugLine="L.TextColor = Colors.RGB(25, 75, 135)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (75),(int) (135)));
 //BA.debugLineNum = 1671;BA.debugLine="L.Gravity = Gravity.CENTER";
_l.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 1673;BA.debugLine="MainPanel.AddView(L, _         10dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1676;BA.debugLine="CurrentTop = CurrentTop + 50dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50)));
 //BA.debugLineNum = 1678;BA.debugLine="Dim Info As Label";
_info = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1680;BA.debugLine="Info.Initialize(\"\")";
_info.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1682;BA.debugLine="Info.Text = \"Enter your information and press Pre";
_info.setText(BA.ObjectToCharSequence("Enter your information and press Predict."));
 //BA.debugLineNum = 1684;BA.debugLine="Info.TextSize = 13";
_info.setTextSize((float) (13));
 //BA.debugLineNum = 1686;BA.debugLine="Info.TextColor = Colors.Gray";
_info.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 1688;BA.debugLine="Info.Gravity = Gravity.CENTER";
_info.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 1690;BA.debugLine="MainPanel.AddView(Info, _         10dip, CurrentT";
mostCurrent._mainpanel.AddView((android.view.View)(_info.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 1693;BA.debugLine="CurrentTop = CurrentTop + 40dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1695;BA.debugLine="End Sub";
return "";
}
public static String  _addradiogroup(String _feature,String _caption,String[] _options,String _defaultvalue) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
int _rows = 0;
int _panelheight = 0;
anywheresoftware.b4a.objects.PanelWrapper _grouppanel = null;
anywheresoftware.b4a.objects.collections.List _grouplist = null;
int _i = 0;
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rb = null;
int _row = 0;
int _col = 0;
int _x = 0;
int _y = 0;
String[] _parts = null;
 //BA.debugLineNum = 1707;BA.debugLine="Sub AddRadioGroup(Feature As String, Caption As St";
 //BA.debugLineNum = 1714;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1715;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1716;BA.debugLine="L.Text = Caption";
_l.setText(BA.ObjectToCharSequence(_caption));
 //BA.debugLineNum = 1717;BA.debugLine="L.TextSize = 15";
_l.setTextSize((float) (15));
 //BA.debugLineNum = 1718;BA.debugLine="L.TextColor = Colors.RGB(35, 55, 75)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (55),(int) (75)));
 //BA.debugLineNum = 1720;BA.debugLine="MainPanel.AddView(L, _         15dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 1723;BA.debugLine="CurrentTop = CurrentTop + 32dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 1729;BA.debugLine="Dim Rows As Int";
_rows = 0;
 //BA.debugLineNum = 1730;BA.debugLine="Rows = Ceil(Options.Length / 2)";
_rows = (int) (anywheresoftware.b4a.keywords.Common.Ceil(_options.length/(double)2));
 //BA.debugLineNum = 1732;BA.debugLine="Dim PanelHeight As Int";
_panelheight = 0;
 //BA.debugLineNum = 1733;BA.debugLine="PanelHeight = Rows * 38dip + 4dip";
_panelheight = (int) (_rows*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38))+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (4)));
 //BA.debugLineNum = 1735;BA.debugLine="Dim GroupPanel As Panel";
_grouppanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 1736;BA.debugLine="GroupPanel.Initialize(\"\")";
_grouppanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1738;BA.debugLine="GroupPanel.Color = Colors.Transparent";
_grouppanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.Transparent);
 //BA.debugLineNum = 1740;BA.debugLine="MainPanel.AddView(GroupPanel, _         10dip, Cu";
mostCurrent._mainpanel.AddView((android.view.View)(_grouppanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),_panelheight);
 //BA.debugLineNum = 1747;BA.debugLine="Dim GroupList As List";
_grouplist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1748;BA.debugLine="GroupList.Initialize";
_grouplist.Initialize();
 //BA.debugLineNum = 1750;BA.debugLine="RadioGroups.Put(Feature, GroupList)";
mostCurrent._radiogroups.Put((Object)(_feature),(Object)(_grouplist.getObject()));
 //BA.debugLineNum = 1753;BA.debugLine="Selected.Put(Feature, DefaultValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_defaultvalue));
 //BA.debugLineNum = 1759;BA.debugLine="For i = 0 To Options.Length - 1";
{
final int step20 = 1;
final int limit20 = (int) (_options.length-1);
_i = (int) (0) ;
for (;_i <= limit20 ;_i = _i + step20 ) {
 //BA.debugLineNum = 1761;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1762;BA.debugLine="RB.Initialize(\"rb\")";
_rb.Initialize(mostCurrent.activityBA,"rb");
 //BA.debugLineNum = 1764;BA.debugLine="RB.Text = Options(i)";
_rb.setText(BA.ObjectToCharSequence(_options[_i]));
 //BA.debugLineNum = 1765;BA.debugLine="RB.TextSize = 13";
_rb.setTextSize((float) (13));
 //BA.debugLineNum = 1766;BA.debugLine="RB.TextColor = Colors.DarkGray";
_rb.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 1768;BA.debugLine="RB.Tag = Feature & \"|\" & Options(i)";
_rb.setTag((Object)(_feature+"|"+_options[_i]));
 //BA.debugLineNum = 1770;BA.debugLine="Dim Row As Int";
_row = 0;
 //BA.debugLineNum = 1771;BA.debugLine="Row = Floor(i / 2)";
_row = (int) (anywheresoftware.b4a.keywords.Common.Floor(_i/(double)2));
 //BA.debugLineNum = 1773;BA.debugLine="Dim Col As Int";
_col = 0;
 //BA.debugLineNum = 1774;BA.debugLine="Col = i Mod 2";
_col = (int) (_i%2);
 //BA.debugLineNum = 1776;BA.debugLine="Dim X As Int";
_x = 0;
 //BA.debugLineNum = 1777;BA.debugLine="X = 5dip + Col * (PageWidth / 2 - 15dip)";
_x = (int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+_col*(_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 1779;BA.debugLine="Dim Y As Int";
_y = 0;
 //BA.debugLineNum = 1780;BA.debugLine="Y = Row * 38dip";
_y = (int) (_row*anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38)));
 //BA.debugLineNum = 1782;BA.debugLine="GroupPanel.AddView(RB, _             X, Y, PageW";
_grouppanel.AddView((android.view.View)(_rb.getObject()),_x,_y,(int) (_pagewidth/(double)2-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 1785;BA.debugLine="GroupList.Add(RB)";
_grouplist.Add((Object)(_rb.getObject()));
 }
};
 //BA.debugLineNum = 1794;BA.debugLine="For i = 0 To GroupList.Size - 1";
{
final int step38 = 1;
final int limit38 = (int) (_grouplist.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit38 ;_i = _i + step38 ) {
 //BA.debugLineNum = 1796;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1797;BA.debugLine="RB = GroupList.Get(i)";
_rb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(_grouplist.Get(_i)));
 //BA.debugLineNum = 1799;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 1800;BA.debugLine="Parts = Regex.Split(\"\\|\", RB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_rb.getTag()));
 //BA.debugLineNum = 1802;BA.debugLine="If Parts.Length = 2 Then";
if (_parts.length==2) { 
 //BA.debugLineNum = 1804;BA.debugLine="If Parts(1) = DefaultValue Then";
if ((_parts[(int) (1)]).equals(_defaultvalue)) { 
 //BA.debugLineNum = 1805;BA.debugLine="RB.Checked = True";
_rb.setChecked(anywheresoftware.b4a.keywords.Common.True);
 }else {
 //BA.debugLineNum = 1807;BA.debugLine="RB.Checked = False";
_rb.setChecked(anywheresoftware.b4a.keywords.Common.False);
 };
 };
 }
};
 //BA.debugLineNum = 1814;BA.debugLine="CurrentTop = CurrentTop + PanelHeight + 10dip";
_currenttop = (int) (_currenttop+_panelheight+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)));
 //BA.debugLineNum = 1816;BA.debugLine="End Sub";
return "";
}
public static String  _addslider(String _feature,String _caption,int _minvalue,int _maxvalue,int _defaultvalue,int _scale,int _decimalplaces) throws Exception{
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.LabelWrapper _valuelabel = null;
double _displayvalue = 0;
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
double _initialvalue = 0;
 //BA.debugLineNum = 1887;BA.debugLine="Sub AddSlider(Feature As String, Caption As String";
 //BA.debugLineNum = 1891;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1893;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1895;BA.debugLine="L.Text = Caption";
_l.setText(BA.ObjectToCharSequence(_caption));
 //BA.debugLineNum = 1897;BA.debugLine="L.TextSize = 15";
_l.setTextSize((float) (15));
 //BA.debugLineNum = 1899;BA.debugLine="L.TextColor = Colors.RGB(35, 55, 75)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (55),(int) (75)));
 //BA.debugLineNum = 1901;BA.debugLine="MainPanel.AddView(L, _         15dip, CurrentTop,";
mostCurrent._mainpanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 1904;BA.debugLine="CurrentTop = CurrentTop + 27dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (27)));
 //BA.debugLineNum = 1906;BA.debugLine="Dim ValueLabel As Label";
_valuelabel = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 1908;BA.debugLine="ValueLabel.Initialize(\"\")";
_valuelabel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 1910;BA.debugLine="ValueLabel.TextSize = 14";
_valuelabel.setTextSize((float) (14));
 //BA.debugLineNum = 1912;BA.debugLine="ValueLabel.TextColor = Colors.RGB(20, 100, 170)";
_valuelabel.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (20),(int) (100),(int) (170)));
 //BA.debugLineNum = 1914;BA.debugLine="Dim DisplayValue As Double";
_displayvalue = 0;
 //BA.debugLineNum = 1916;BA.debugLine="DisplayValue = DefaultValue";
_displayvalue = _defaultvalue;
 //BA.debugLineNum = 1918;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 1920;BA.debugLine="DisplayValue = DefaultValue / 10";
_displayvalue = _defaultvalue/(double)10;
 };
 //BA.debugLineNum = 1924;BA.debugLine="ValueLabel.Text = NumberFormat2( _         Displa";
_valuelabel.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_displayvalue,(int) (1),_decimalplaces,_decimalplaces,anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 1927;BA.debugLine="MainPanel.AddView(ValueLabel, _         PageWidth";
mostCurrent._mainpanel.AddView((android.view.View)(_valuelabel.getObject()),(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (90))),(int) (_currenttop-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (75)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 1931;BA.debugLine="SliderLabels.Put(Feature, ValueLabel)";
mostCurrent._sliderlabels.Put((Object)(_feature),(Object)(_valuelabel.getObject()));
 //BA.debugLineNum = 1933;BA.debugLine="Dim SB As SeekBar";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
 //BA.debugLineNum = 1935;BA.debugLine="SB.Initialize(\"sb\")";
_sb.Initialize(mostCurrent.activityBA,"sb");
 //BA.debugLineNum = 1937;BA.debugLine="SB.Max = MaxValue - MinValue";
_sb.setMax((int) (_maxvalue-_minvalue));
 //BA.debugLineNum = 1939;BA.debugLine="SB.Value = DefaultValue - MinValue";
_sb.setValue((int) (_defaultvalue-_minvalue));
 //BA.debugLineNum = 1941;BA.debugLine="SB.Tag = Feature & \"|\" & MinValue & \"|\" & Scale";
_sb.setTag((Object)(_feature+"|"+BA.NumberToString(_minvalue)+"|"+BA.NumberToString(_scale)));
 //BA.debugLineNum = 1943;BA.debugLine="MainPanel.AddView(SB, _         15dip, CurrentTop";
mostCurrent._mainpanel.AddView((android.view.View)(_sb.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_currenttop,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 1946;BA.debugLine="Dim InitialValue As Double";
_initialvalue = 0;
 //BA.debugLineNum = 1948;BA.debugLine="InitialValue = DefaultValue";
_initialvalue = _defaultvalue;
 //BA.debugLineNum = 1950;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 1952;BA.debugLine="InitialValue = DefaultValue / 10";
_initialvalue = _defaultvalue/(double)10;
 };
 //BA.debugLineNum = 1956;BA.debugLine="Selected.Put(Feature, InitialValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_initialvalue));
 //BA.debugLineNum = 1958;BA.debugLine="CurrentTop = CurrentTop + 48dip";
_currenttop = (int) (_currenttop+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (48)));
 //BA.debugLineNum = 1960;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _buildhybridsample(anywheresoftware.b4a.objects.collections.List _inputvalues,anywheresoftware.b4a.objects.collections.List _background,int _mask) throws Exception{
anywheresoftware.b4a.objects.collections.List _hybrid = null;
int _i = 0;
 //BA.debugLineNum = 1158;BA.debugLine="Private Sub BuildHybridSample(InputValues As List,";
 //BA.debugLineNum = 1161;BA.debugLine="Dim Hybrid As List";
_hybrid = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1163;BA.debugLine="Hybrid.Initialize";
_hybrid.Initialize();
 //BA.debugLineNum = 1165;BA.debugLine="For i = 0 To 15";
{
final int step3 = 1;
final int limit3 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 1167;BA.debugLine="If Bit.And(Mask, Bit.ShiftLeft(1, i)) <> 0 Then";
if (anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i))!=0) { 
 //BA.debugLineNum = 1169;BA.debugLine="Hybrid.Add(InputValues.Get(i))";
_hybrid.Add(_inputvalues.Get(_i));
 }else {
 //BA.debugLineNum = 1173;BA.debugLine="Hybrid.Add(Background.Get(i))";
_hybrid.Add(_background.Get(_i));
 };
 }
};
 //BA.debugLineNum = 1179;BA.debugLine="Return Hybrid";
if (true) return _hybrid;
 //BA.debugLineNum = 1181;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _buildinputvalues() throws Exception{
anywheresoftware.b4a.objects.collections.List _input = null;
 //BA.debugLineNum = 2019;BA.debugLine="Sub BuildInputValues As List";
 //BA.debugLineNum = 2021;BA.debugLine="Dim Input As List";
_input = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2023;BA.debugLine="Input.Initialize";
_input.Initialize();
 //BA.debugLineNum = 2025;BA.debugLine="Input.Add(Selected.Get(\"Gender\"))";
_input.Add(mostCurrent._selected.Get((Object)("Gender")));
 //BA.debugLineNum = 2027;BA.debugLine="Input.Add(Selected.Get(\"Age\"))";
_input.Add(mostCurrent._selected.Get((Object)("Age")));
 //BA.debugLineNum = 2030;BA.debugLine="Input.Add(Selected.Get(\"Height\") / 100.0)";
_input.Add((Object)((double)(BA.ObjectToNumber(mostCurrent._selected.Get((Object)("Height"))))/(double)100.0));
 //BA.debugLineNum = 2032;BA.debugLine="Input.Add(Selected.Get(\"Weight\"))";
_input.Add(mostCurrent._selected.Get((Object)("Weight")));
 //BA.debugLineNum = 2034;BA.debugLine="Input.Add(Selected.Get(\"family_history_with_overw";
_input.Add(mostCurrent._selected.Get((Object)("family_history_with_overweight")));
 //BA.debugLineNum = 2036;BA.debugLine="Input.Add(Selected.Get(\"FAVC\"))";
_input.Add(mostCurrent._selected.Get((Object)("FAVC")));
 //BA.debugLineNum = 2038;BA.debugLine="Input.Add(Selected.Get(\"FCVC\"))";
_input.Add(mostCurrent._selected.Get((Object)("FCVC")));
 //BA.debugLineNum = 2040;BA.debugLine="Input.Add(Selected.Get(\"NCP\"))";
_input.Add(mostCurrent._selected.Get((Object)("NCP")));
 //BA.debugLineNum = 2042;BA.debugLine="Input.Add(Selected.Get(\"CAEC\"))";
_input.Add(mostCurrent._selected.Get((Object)("CAEC")));
 //BA.debugLineNum = 2044;BA.debugLine="Input.Add(Selected.Get(\"SMOKE\"))";
_input.Add(mostCurrent._selected.Get((Object)("SMOKE")));
 //BA.debugLineNum = 2046;BA.debugLine="Input.Add(Selected.Get(\"CH2O\"))";
_input.Add(mostCurrent._selected.Get((Object)("CH2O")));
 //BA.debugLineNum = 2048;BA.debugLine="Input.Add(Selected.Get(\"SCC\"))";
_input.Add(mostCurrent._selected.Get((Object)("SCC")));
 //BA.debugLineNum = 2050;BA.debugLine="Input.Add(Selected.Get(\"FAF\"))";
_input.Add(mostCurrent._selected.Get((Object)("FAF")));
 //BA.debugLineNum = 2052;BA.debugLine="Input.Add(Selected.Get(\"TUE\"))";
_input.Add(mostCurrent._selected.Get((Object)("TUE")));
 //BA.debugLineNum = 2054;BA.debugLine="Input.Add(Selected.Get(\"CALC\"))";
_input.Add(mostCurrent._selected.Get((Object)("CALC")));
 //BA.debugLineNum = 2056;BA.debugLine="Input.Add(Selected.Get(\"MTRANS\"))";
_input.Add(mostCurrent._selected.Get((Object)("MTRANS")));
 //BA.debugLineNum = 2058;BA.debugLine="Return Input";
if (true) return _input;
 //BA.debugLineNum = 2060;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.Map  _calculatekernelshap(anywheresoftware.b4a.objects.collections.List _inputvalues,int _backgroundsamplecount) throws Exception{
anywheresoftware.b4a.objects.collections.Map _output = null;
anywheresoftware.b4a.objects.collections.List _originalx = null;
int[] _originalscores = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
int _targetclass = 0;
double _originaloutput = 0;
anywheresoftware.b4a.objects.collections.List _bgsamples = null;
double _basevalue = 0;
anywheresoftware.b4a.objects.collections.List _bg = null;
double _score = 0;
anywheresoftware.b4a.objects.collections.List _coalitions = null;
int _n = 0;
double[][] _a = null;
double[] _b = null;
int _c = 0;
int _mask = 0;
double _kernelweight = 0;
double _coalitionvalue = 0;
int _bb = 0;
anywheresoftware.b4a.objects.collections.List _background = null;
anywheresoftware.b4a.objects.collections.List _hybrid = null;
double _y = 0;
int _biti = 0;
int _bitj = 0;
anywheresoftware.b4a.objects.collections.List _shap = null;
anywheresoftware.b4a.objects.collections.List _shapvalues = null;
double _shapsum = 0;
double _value = 0;
 //BA.debugLineNum = 1310;BA.debugLine="Public Sub CalculateKernelSHAP( _     InputValues";
 //BA.debugLineNum = 1314;BA.debugLine="Dim Output As Map";
_output = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 1316;BA.debugLine="Output.Initialize";
_output.Initialize();
 //BA.debugLineNum = 1322;BA.debugLine="If InputValues.IsInitialized = False Or InputValu";
if (_inputvalues.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _inputvalues.getSize()!=16) { 
 //BA.debugLineNum = 1324;BA.debugLine="Output.Put(\"error\", \"Invalid input vector.\")";
_output.Put((Object)("error"),(Object)("Invalid input vector."));
 //BA.debugLineNum = 1326;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1330;BA.debugLine="If BackgroundRows.IsInitialized = False Or Backgr";
if (_backgroundrows.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _backgroundrows.getSize()==0) { 
 //BA.debugLineNum = 1332;BA.debugLine="Output.Put(\"error\", \"Background not loaded.\")";
_output.Put((Object)("error"),(Object)("Background not loaded."));
 //BA.debugLineNum = 1334;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1338;BA.debugLine="If PairWeights.IsInitialized = False Or PairWeigh";
if (_pairweights.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _pairweights.getSize()!=21) { 
 //BA.debugLineNum = 1340;BA.debugLine="Output.Put(\"error\", \"SVM weights not prepared.\")";
_output.Put((Object)("error"),(Object)("SVM weights not prepared."));
 //BA.debugLineNum = 1342;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1350;BA.debugLine="Dim OriginalX As List";
_originalx = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1352;BA.debugLine="OriginalX = EncodeSVMInput(InputValues)";
_originalx = _encodesvminput(_inputvalues);
 //BA.debugLineNum = 1354;BA.debugLine="If OriginalX.Size <> 31 Then";
if (_originalx.getSize()!=31) { 
 //BA.debugLineNum = 1356;BA.debugLine="Output.Put(\"error\", \"Invalid input encoding.\")";
_output.Put((Object)("error"),(Object)("Invalid input encoding."));
 //BA.debugLineNum = 1358;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1366;BA.debugLine="Dim OriginalScores(7) As Int";
_originalscores = new int[(int) (7)];
;
 //BA.debugLineNum = 1368;BA.debugLine="For p = 0 To 20";
{
final int step22 = 1;
final int limit22 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit22 ;_p = _p + step22 ) {
 //BA.debugLineNum = 1370;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1372;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 1374;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 1376;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 1378;BA.debugLine="For f = 0 To 30";
{
final int step27 = 1;
final int limit27 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit27 ;_f = _f + step27 ) {
 //BA.debugLineNum = 1380;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_originalx.Get(_f)));
 }
};
 //BA.debugLineNum = 1385;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 1387;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 1389;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 1391;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 1393;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 1395;BA.debugLine="OriginalScores(i) = OriginalScores(i) + 1";
_originalscores[_i] = (int) (_originalscores[_i]+1);
 }else {
 //BA.debugLineNum = 1399;BA.debugLine="OriginalScores(j) = OriginalScores(j) + 1";
_originalscores[_j] = (int) (_originalscores[_j]+1);
 };
 }
};
 //BA.debugLineNum = 1405;BA.debugLine="Dim TargetClass As Int = 0";
_targetclass = (int) (0);
 //BA.debugLineNum = 1407;BA.debugLine="For i = 1 To 6";
{
final int step41 = 1;
final int limit41 = (int) (6);
_i = (int) (1) ;
for (;_i <= limit41 ;_i = _i + step41 ) {
 //BA.debugLineNum = 1409;BA.debugLine="If OriginalScores(i) > OriginalScores(TargetClas";
if (_originalscores[_i]>_originalscores[_targetclass]) { 
 //BA.debugLineNum = 1411;BA.debugLine="TargetClass = i";
_targetclass = _i;
 };
 }
};
 //BA.debugLineNum = 1417;BA.debugLine="Dim OriginalOutput As Double";
_originaloutput = 0;
 //BA.debugLineNum = 1419;BA.debugLine="OriginalOutput = OriginalScores(TargetClass) / 6.";
_originaloutput = _originalscores[_targetclass]/(double)6.0;
 //BA.debugLineNum = 1421;BA.debugLine="Log(\"Target class: \" & Classes.Get(TargetClass))";
anywheresoftware.b4a.keywords.Common.LogImpl("21048687","Target class: "+BA.ObjectToString(_classes.Get(_targetclass)),0);
 //BA.debugLineNum = 1423;BA.debugLine="Log(\"Target class votes: \" & OriginalScores(Targe";
anywheresoftware.b4a.keywords.Common.LogImpl("21048689","Target class votes: "+BA.NumberToString(_originalscores[_targetclass]),0);
 //BA.debugLineNum = 1425;BA.debugLine="Log(\"Target voting score: \" & OriginalOutput)";
anywheresoftware.b4a.keywords.Common.LogImpl("21048691","Target voting score: "+BA.NumberToString(_originaloutput),0);
 //BA.debugLineNum = 1431;BA.debugLine="Dim BGSamples As List";
_bgsamples = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1433;BA.debugLine="BGSamples = SelectBackgroundSamples( _         Ma";
_bgsamples = _selectbackgroundsamples((int) (anywheresoftware.b4a.keywords.Common.Max(1,_backgroundsamplecount)));
 //BA.debugLineNum = 1436;BA.debugLine="If BGSamples.Size = 0 Then";
if (_bgsamples.getSize()==0) { 
 //BA.debugLineNum = 1438;BA.debugLine="Output.Put(\"error\", \"No background samples selec";
_output.Put((Object)("error"),(Object)("No background samples selected."));
 //BA.debugLineNum = 1440;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1448;BA.debugLine="Dim BaseValue As Double = 0";
_basevalue = 0;
 //BA.debugLineNum = 1450;BA.debugLine="For i = 0 To BGSamples.Size - 1";
{
final int step58 = 1;
final int limit58 = (int) (_bgsamples.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit58 ;_i = _i + step58 ) {
 //BA.debugLineNum = 1452;BA.debugLine="Dim BG As List";
_bg = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1454;BA.debugLine="BG = BGSamples.Get(i)";
_bg = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_bgsamples.Get(_i)));
 //BA.debugLineNum = 1456;BA.debugLine="Dim Score As Double";
_score = 0;
 //BA.debugLineNum = 1458;BA.debugLine="Score = GetTargetClassScore(BG, TargetClass)";
_score = _gettargetclassscore(_bg,_targetclass);
 //BA.debugLineNum = 1460;BA.debugLine="BaseValue = BaseValue + Score";
_basevalue = _basevalue+_score;
 }
};
 //BA.debugLineNum = 1464;BA.debugLine="BaseValue = BaseValue / BGSamples.Size";
_basevalue = _basevalue/(double)_bgsamples.getSize();
 //BA.debugLineNum = 1470;BA.debugLine="Dim Coalitions As List";
_coalitions = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1472;BA.debugLine="Coalitions = GenerateCoalitions(SHAPCoalitionCoun";
_coalitions = _generatecoalitions(_shapcoalitioncount);
 //BA.debugLineNum = 1474;BA.debugLine="Dim N As Int = 17";
_n = (int) (17);
 //BA.debugLineNum = 1476;BA.debugLine="Dim A(17, 17) As Double";
_a = new double[(int) (17)][];
{
int d0 = _a.length;
int d1 = (int) (17);
for (int i0 = 0;i0 < d0;i0++) {
_a[i0] = new double[d1];
}
}
;
 //BA.debugLineNum = 1478;BA.debugLine="Dim B(17) As Double";
_b = new double[(int) (17)];
;
 //BA.debugLineNum = 1484;BA.debugLine="For c = 0 To Coalitions.Size - 1";
{
final int step71 = 1;
final int limit71 = (int) (_coalitions.getSize()-1);
_c = (int) (0) ;
for (;_c <= limit71 ;_c = _c + step71 ) {
 //BA.debugLineNum = 1486;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1488;BA.debugLine="Mask = Coalitions.Get(c)";
_mask = (int)(BA.ObjectToNumber(_coalitions.Get(_c)));
 //BA.debugLineNum = 1490;BA.debugLine="Dim KernelWeight As Double";
_kernelweight = 0;
 //BA.debugLineNum = 1492;BA.debugLine="KernelWeight = CalculateKernelWeight(Mask)";
_kernelweight = _calculatekernelweight(_mask);
 //BA.debugLineNum = 1494;BA.debugLine="If KernelWeight <= 0 Then Continue";
if (_kernelweight<=0) { 
if (true) continue;};
 //BA.debugLineNum = 1496;BA.debugLine="Dim CoalitionValue As Double = 0";
_coalitionvalue = 0;
 //BA.debugLineNum = 1498;BA.debugLine="For bb = 0 To BGSamples.Size - 1";
{
final int step78 = 1;
final int limit78 = (int) (_bgsamples.getSize()-1);
_bb = (int) (0) ;
for (;_bb <= limit78 ;_bb = _bb + step78 ) {
 //BA.debugLineNum = 1500;BA.debugLine="Dim Background As List";
_background = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1502;BA.debugLine="Background = BGSamples.Get(bb)";
_background = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_bgsamples.Get(_bb)));
 //BA.debugLineNum = 1504;BA.debugLine="Dim Hybrid As List";
_hybrid = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1506;BA.debugLine="Hybrid = BuildHybridSample( _                 I";
_hybrid = _buildhybridsample(_inputvalues,_background,_mask);
 //BA.debugLineNum = 1509;BA.debugLine="CoalitionValue = CoalitionValue + _";
_coalitionvalue = _coalitionvalue+_gettargetclassscore(_hybrid,_targetclass);
 }
};
 //BA.debugLineNum = 1514;BA.debugLine="CoalitionValue = CoalitionValue / BGSamples.Size";
_coalitionvalue = _coalitionvalue/(double)_bgsamples.getSize();
 //BA.debugLineNum = 1516;BA.debugLine="Dim Y As Double";
_y = 0;
 //BA.debugLineNum = 1518;BA.debugLine="Y = CoalitionValue - BaseValue";
_y = _coalitionvalue-_basevalue;
 //BA.debugLineNum = 1524;BA.debugLine="For i = 0 To 15";
{
final int step88 = 1;
final int limit88 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit88 ;_i = _i + step88 ) {
 //BA.debugLineNum = 1526;BA.debugLine="Dim BitI As Int";
_biti = 0;
 //BA.debugLineNum = 1528;BA.debugLine="BitI = Bit.And(Mask, Bit.ShiftLeft(1, i))";
_biti = anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i));
 //BA.debugLineNum = 1530;BA.debugLine="If BitI <> 0 Then";
if (_biti!=0) { 
 //BA.debugLineNum = 1532;BA.debugLine="B(i) = B(i) + KernelWeight * Y";
_b[_i] = _b[_i]+_kernelweight*_y;
 //BA.debugLineNum = 1534;BA.debugLine="For j = 0 To 15";
{
final int step93 = 1;
final int limit93 = (int) (15);
_j = (int) (0) ;
for (;_j <= limit93 ;_j = _j + step93 ) {
 //BA.debugLineNum = 1536;BA.debugLine="Dim BitJ As Int";
_bitj = 0;
 //BA.debugLineNum = 1538;BA.debugLine="BitJ = Bit.And(Mask, Bit.ShiftLeft(1, j))";
_bitj = anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_j));
 //BA.debugLineNum = 1540;BA.debugLine="If BitJ <> 0 Then";
if (_bitj!=0) { 
 //BA.debugLineNum = 1542;BA.debugLine="A(i, j) = A(i, j) + KernelWeight";
_a[_i][_j] = _a[_i][_j]+_kernelweight;
 };
 }
};
 };
 }
};
 }
};
 //BA.debugLineNum = 1558;BA.debugLine="For i = 0 To 15";
{
final int step103 = 1;
final int limit103 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit103 ;_i = _i + step103 ) {
 //BA.debugLineNum = 1560;BA.debugLine="A(i, i) = A(i, i) + 0.00000001";
_a[_i][_i] = _a[_i][_i]+0.00000001;
 }
};
 //BA.debugLineNum = 1568;BA.debugLine="For i = 0 To 15";
{
final int step106 = 1;
final int limit106 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit106 ;_i = _i + step106 ) {
 //BA.debugLineNum = 1570;BA.debugLine="A(i, 16) = 1";
_a[_i][(int) (16)] = 1;
 //BA.debugLineNum = 1572;BA.debugLine="A(16, i) = 1";
_a[(int) (16)][_i] = 1;
 }
};
 //BA.debugLineNum = 1576;BA.debugLine="A(16, 16) = 0";
_a[(int) (16)][(int) (16)] = 0;
 //BA.debugLineNum = 1578;BA.debugLine="B(16) = OriginalOutput - BaseValue";
_b[(int) (16)] = _originaloutput-_basevalue;
 //BA.debugLineNum = 1584;BA.debugLine="Dim SHAP As List";
_shap = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1586;BA.debugLine="SHAP = SolveLinearSystem(A, B, N)";
_shap = _solvelinearsystem(_a,_b,_n);
 //BA.debugLineNum = 1588;BA.debugLine="If SHAP.Size <> 17 Then";
if (_shap.getSize()!=17) { 
 //BA.debugLineNum = 1590;BA.debugLine="Output.Put(\"error\", \"SHAP regression failed.\")";
_output.Put((Object)("error"),(Object)("SHAP regression failed."));
 //BA.debugLineNum = 1592;BA.debugLine="Return Output";
if (true) return _output;
 };
 //BA.debugLineNum = 1600;BA.debugLine="Dim SHAPValues As List";
_shapvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1602;BA.debugLine="SHAPValues.Initialize";
_shapvalues.Initialize();
 //BA.debugLineNum = 1604;BA.debugLine="Dim SHAPSum As Double = 0";
_shapsum = 0;
 //BA.debugLineNum = 1606;BA.debugLine="For i = 0 To 15";
{
final int step121 = 1;
final int limit121 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit121 ;_i = _i + step121 ) {
 //BA.debugLineNum = 1608;BA.debugLine="Dim Value As Double";
_value = 0;
 //BA.debugLineNum = 1610;BA.debugLine="Value = SHAP.Get(i)";
_value = (double)(BA.ObjectToNumber(_shap.Get(_i)));
 //BA.debugLineNum = 1612;BA.debugLine="SHAPValues.Add(Value)";
_shapvalues.Add((Object)(_value));
 //BA.debugLineNum = 1614;BA.debugLine="SHAPSum = SHAPSum + Value";
_shapsum = _shapsum+_value;
 }
};
 //BA.debugLineNum = 1618;BA.debugLine="Output.Put(\"target_class\", Classes.Get(TargetClas";
_output.Put((Object)("target_class"),_classes.Get(_targetclass));
 //BA.debugLineNum = 1620;BA.debugLine="Output.Put(\"target_class_index\", TargetClass)";
_output.Put((Object)("target_class_index"),(Object)(_targetclass));
 //BA.debugLineNum = 1622;BA.debugLine="Output.Put(\"target_votes\", OriginalScores(TargetC";
_output.Put((Object)("target_votes"),(Object)(_originalscores[_targetclass]));
 //BA.debugLineNum = 1624;BA.debugLine="Output.Put(\"base_value\", BaseValue)";
_output.Put((Object)("base_value"),(Object)(_basevalue));
 //BA.debugLineNum = 1626;BA.debugLine="Output.Put(\"prediction_value\", OriginalOutput)";
_output.Put((Object)("prediction_value"),(Object)(_originaloutput));
 //BA.debugLineNum = 1628;BA.debugLine="Output.Put(\"shap_values\", SHAPValues)";
_output.Put((Object)("shap_values"),(Object)(_shapvalues.getObject()));
 //BA.debugLineNum = 1630;BA.debugLine="Output.Put(\"shap_sum\", SHAPSum)";
_output.Put((Object)("shap_sum"),(Object)(_shapsum));
 //BA.debugLineNum = 1632;BA.debugLine="Output.Put(\"background_count\", BGSamples.Size)";
_output.Put((Object)("background_count"),(Object)(_bgsamples.getSize()));
 //BA.debugLineNum = 1634;BA.debugLine="Output.Put(\"coalition_count\", Coalitions.Size)";
_output.Put((Object)("coalition_count"),(Object)(_coalitions.getSize()));
 //BA.debugLineNum = 1636;BA.debugLine="Output.Put(\"reconstructed_value\", BaseValue + SHA";
_output.Put((Object)("reconstructed_value"),(Object)(_basevalue+_shapsum));
 //BA.debugLineNum = 1638;BA.debugLine="Log(\"KernelSHAP completed.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("21048904","KernelSHAP completed.",0);
 //BA.debugLineNum = 1640;BA.debugLine="Log(\"Target class: \" & Classes.Get(TargetClass))";
anywheresoftware.b4a.keywords.Common.LogImpl("21048906","Target class: "+BA.ObjectToString(_classes.Get(_targetclass)),0);
 //BA.debugLineNum = 1642;BA.debugLine="Log(\"Base value: \" & BaseValue)";
anywheresoftware.b4a.keywords.Common.LogImpl("21048908","Base value: "+BA.NumberToString(_basevalue),0);
 //BA.debugLineNum = 1644;BA.debugLine="Log(\"Prediction value: \" & OriginalOutput)";
anywheresoftware.b4a.keywords.Common.LogImpl("21048910","Prediction value: "+BA.NumberToString(_originaloutput),0);
 //BA.debugLineNum = 1646;BA.debugLine="Log(\"SHAP sum: \" & SHAPSum)";
anywheresoftware.b4a.keywords.Common.LogImpl("21048912","SHAP sum: "+BA.NumberToString(_shapsum),0);
 //BA.debugLineNum = 1648;BA.debugLine="Log(\"Reconstructed value: \" & (BaseValue + SHAPSu";
anywheresoftware.b4a.keywords.Common.LogImpl("21048914","Reconstructed value: "+BA.NumberToString((_basevalue+_shapsum)),0);
 //BA.debugLineNum = 1650;BA.debugLine="Return Output";
if (true) return _output;
 //BA.debugLineNum = 1652;BA.debugLine="End Sub";
return null;
}
public static double  _calculatekernelweight(int _mask) throws Exception{
int _s = 0;
int _i = 0;
double _c = 0;
 //BA.debugLineNum = 1125;BA.debugLine="Private Sub CalculateKernelWeight(Mask As Int) As";
 //BA.debugLineNum = 1127;BA.debugLine="Dim S As Int = 0";
_s = (int) (0);
 //BA.debugLineNum = 1129;BA.debugLine="For i = 0 To 15";
{
final int step2 = 1;
final int limit2 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 1131;BA.debugLine="If Bit.And(Mask, Bit.ShiftLeft(1, i)) <> 0 Then";
if (anywheresoftware.b4a.keywords.Common.Bit.And(_mask,anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i))!=0) { 
 //BA.debugLineNum = 1133;BA.debugLine="S = S + 1";
_s = (int) (_s+1);
 };
 }
};
 //BA.debugLineNum = 1139;BA.debugLine="If S = 0 Or S = 16 Then";
if (_s==0 || _s==16) { 
 //BA.debugLineNum = 1141;BA.debugLine="Return 0";
if (true) return 0;
 };
 //BA.debugLineNum = 1145;BA.debugLine="Dim C As Double";
_c = 0;
 //BA.debugLineNum = 1147;BA.debugLine="C = Combination(16, S)";
_c = _combination((int) (16),_s);
 //BA.debugLineNum = 1149;BA.debugLine="Return 15 / (C * S * (16 - S))";
if (true) return 15/(double)(_c*_s*(16-_s));
 //BA.debugLineNum = 1151;BA.debugLine="End Sub";
return 0;
}
public static double  _combination(int _n,int _r) throws Exception{
double _result = 0;
int _i = 0;
 //BA.debugLineNum = 1100;BA.debugLine="Private Sub Combination(N As Int, R As Int) As Dou";
 //BA.debugLineNum = 1102;BA.debugLine="If R > N - R Then";
if (_r>_n-_r) { 
 //BA.debugLineNum = 1104;BA.debugLine="R = N - R";
_r = (int) (_n-_r);
 };
 //BA.debugLineNum = 1108;BA.debugLine="Dim Result As Double = 1";
_result = 1;
 //BA.debugLineNum = 1110;BA.debugLine="For i = 1 To R";
{
final int step5 = 1;
final int limit5 = _r;
_i = (int) (1) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 1112;BA.debugLine="Result = Result * (N - R + i) / i";
_result = _result*(_n-_r+_i)/(double)_i;
 }
};
 //BA.debugLineNum = 1116;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1118;BA.debugLine="End Sub";
return 0;
}
public static anywheresoftware.b4a.objects.collections.List  _encodesvminput(anywheresoftware.b4a.objects.collections.List _raw) throws Exception{
anywheresoftware.b4a.objects.collections.List _x = null;
anywheresoftware.b4a.objects.collections.List _catindices = null;
int _i = 0;
int _index = 0;
String _selectedvalue = "";
anywheresoftware.b4a.objects.collections.List _levels = null;
boolean _found = false;
int _j = 0;
int _onehotvalue = 0;
anywheresoftware.b4a.objects.collections.List _numindices = null;
double _value = 0;
double _mean = 0;
double _scale = 0;
 //BA.debugLineNum = 625;BA.debugLine="Private Sub EncodeSVMInput(Raw As List) As List";
 //BA.debugLineNum = 627;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 629;BA.debugLine="X.Initialize";
_x.Initialize();
 //BA.debugLineNum = 631;BA.debugLine="If Raw.IsInitialized = False Or Raw.Size <> 16 Th";
if (_raw.IsInitialized()==anywheresoftware.b4a.keywords.Common.False || _raw.getSize()!=16) { 
 //BA.debugLineNum = 633;BA.debugLine="Return X";
if (true) return _x;
 };
 //BA.debugLineNum = 641;BA.debugLine="Dim CatIndices As List";
_catindices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 643;BA.debugLine="CatIndices.Initialize";
_catindices.Initialize();
 //BA.debugLineNum = 645;BA.debugLine="CatIndices.Add(0)";
_catindices.Add((Object)(0));
 //BA.debugLineNum = 646;BA.debugLine="CatIndices.Add(4)";
_catindices.Add((Object)(4));
 //BA.debugLineNum = 647;BA.debugLine="CatIndices.Add(5)";
_catindices.Add((Object)(5));
 //BA.debugLineNum = 648;BA.debugLine="CatIndices.Add(8)";
_catindices.Add((Object)(8));
 //BA.debugLineNum = 649;BA.debugLine="CatIndices.Add(9)";
_catindices.Add((Object)(9));
 //BA.debugLineNum = 650;BA.debugLine="CatIndices.Add(11)";
_catindices.Add((Object)(11));
 //BA.debugLineNum = 651;BA.debugLine="CatIndices.Add(14)";
_catindices.Add((Object)(14));
 //BA.debugLineNum = 652;BA.debugLine="CatIndices.Add(15)";
_catindices.Add((Object)(15));
 //BA.debugLineNum = 654;BA.debugLine="For i = 0 To 7";
{
final int step16 = 1;
final int limit16 = (int) (7);
_i = (int) (0) ;
for (;_i <= limit16 ;_i = _i + step16 ) {
 //BA.debugLineNum = 656;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 658;BA.debugLine="Index = CatIndices.Get(i)";
_index = (int)(BA.ObjectToNumber(_catindices.Get(_i)));
 //BA.debugLineNum = 660;BA.debugLine="Dim SelectedValue As String";
_selectedvalue = "";
 //BA.debugLineNum = 662;BA.debugLine="SelectedValue = Raw.Get(Index)";
_selectedvalue = BA.ObjectToString(_raw.Get(_index));
 //BA.debugLineNum = 664;BA.debugLine="Dim Levels As List";
_levels = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 666;BA.debugLine="Levels = Categories.Get(i)";
_levels = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_categories.Get(_i)));
 //BA.debugLineNum = 668;BA.debugLine="Dim Found As Boolean = False";
_found = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 670;BA.debugLine="For j = 0 To Levels.Size - 1";
{
final int step24 = 1;
final int limit24 = (int) (_levels.getSize()-1);
_j = (int) (0) ;
for (;_j <= limit24 ;_j = _j + step24 ) {
 //BA.debugLineNum = 672;BA.debugLine="Dim OneHotValue As Int = 0";
_onehotvalue = (int) (0);
 //BA.debugLineNum = 674;BA.debugLine="If SelectedValue = Levels.Get(j) Then";
if ((_selectedvalue).equals(BA.ObjectToString(_levels.Get(_j)))) { 
 //BA.debugLineNum = 676;BA.debugLine="OneHotValue = 1";
_onehotvalue = (int) (1);
 //BA.debugLineNum = 678;BA.debugLine="Found = True";
_found = anywheresoftware.b4a.keywords.Common.True;
 };
 //BA.debugLineNum = 682;BA.debugLine="X.Add(OneHotValue)";
_x.Add((Object)(_onehotvalue));
 }
};
 //BA.debugLineNum = 686;BA.debugLine="If Found = False Then";
if (_found==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 688;BA.debugLine="Log(\"Unknown category: \" & SelectedValue)";
anywheresoftware.b4a.keywords.Common.LogImpl("2524351","Unknown category: "+_selectedvalue,0);
 //BA.debugLineNum = 690;BA.debugLine="X.Clear";
_x.Clear();
 //BA.debugLineNum = 692;BA.debugLine="Return X";
if (true) return _x;
 };
 }
};
 //BA.debugLineNum = 702;BA.debugLine="Dim NumIndices As List";
_numindices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 704;BA.debugLine="NumIndices.Initialize";
_numindices.Initialize();
 //BA.debugLineNum = 706;BA.debugLine="NumIndices.Add(1)";
_numindices.Add((Object)(1));
 //BA.debugLineNum = 707;BA.debugLine="NumIndices.Add(2)";
_numindices.Add((Object)(2));
 //BA.debugLineNum = 708;BA.debugLine="NumIndices.Add(3)";
_numindices.Add((Object)(3));
 //BA.debugLineNum = 709;BA.debugLine="NumIndices.Add(6)";
_numindices.Add((Object)(6));
 //BA.debugLineNum = 710;BA.debugLine="NumIndices.Add(7)";
_numindices.Add((Object)(7));
 //BA.debugLineNum = 711;BA.debugLine="NumIndices.Add(10)";
_numindices.Add((Object)(10));
 //BA.debugLineNum = 712;BA.debugLine="NumIndices.Add(12)";
_numindices.Add((Object)(12));
 //BA.debugLineNum = 713;BA.debugLine="NumIndices.Add(13)";
_numindices.Add((Object)(13));
 //BA.debugLineNum = 715;BA.debugLine="For i = 0 To 7";
{
final int step48 = 1;
final int limit48 = (int) (7);
_i = (int) (0) ;
for (;_i <= limit48 ;_i = _i + step48 ) {
 //BA.debugLineNum = 717;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 719;BA.debugLine="Index = NumIndices.Get(i)";
_index = (int)(BA.ObjectToNumber(_numindices.Get(_i)));
 //BA.debugLineNum = 721;BA.debugLine="Dim Value As Double";
_value = 0;
 //BA.debugLineNum = 723;BA.debugLine="Value = Raw.Get(Index)";
_value = (double)(BA.ObjectToNumber(_raw.Get(_index)));
 //BA.debugLineNum = 725;BA.debugLine="Dim Mean As Double";
_mean = 0;
 //BA.debugLineNum = 727;BA.debugLine="Mean = NumericMean.Get(i)";
_mean = (double)(BA.ObjectToNumber(_numericmean.Get(_i)));
 //BA.debugLineNum = 729;BA.debugLine="Dim Scale As Double";
_scale = 0;
 //BA.debugLineNum = 731;BA.debugLine="Scale = NumericScale.Get(i)";
_scale = (double)(BA.ObjectToNumber(_numericscale.Get(_i)));
 //BA.debugLineNum = 733;BA.debugLine="X.Add((Value - Mean) / Scale)";
_x.Add((Object)((_value-_mean)/(double)_scale));
 }
};
 //BA.debugLineNum = 737;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 739;BA.debugLine="X.Clear";
_x.Clear();
 };
 //BA.debugLineNum = 743;BA.debugLine="Return X";
if (true) return _x;
 //BA.debugLineNum = 745;BA.debugLine="End Sub";
return null;
}
public static anywheresoftware.b4a.objects.collections.List  _generatecoalitions(int _numberofcoalitions) throws Exception{
anywheresoftware.b4a.objects.collections.List _result = null;
anywheresoftware.b4a.objects.collections.Map _used = null;
int _i = 0;
int _mask = 0;
int _s = 0;
anywheresoftware.b4a.objects.collections.List _featureorder = null;
int _j = 0;
Object _temp = null;
int _featureindex = 0;
 //BA.debugLineNum = 991;BA.debugLine="Private Sub GenerateCoalitions(NumberOfCoalitions";
 //BA.debugLineNum = 993;BA.debugLine="Dim Result As List";
_result = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 995;BA.debugLine="Result.Initialize";
_result.Initialize();
 //BA.debugLineNum = 997;BA.debugLine="Dim Used As Map";
_used = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 999;BA.debugLine="Used.Initialize";
_used.Initialize();
 //BA.debugLineNum = 1005;BA.debugLine="For i = 0 To 15";
{
final int step5 = 1;
final int limit5 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 1007;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1009;BA.debugLine="Mask = Bit.ShiftLeft(1, i)";
_mask = anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i);
 //BA.debugLineNum = 1011;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 //BA.debugLineNum = 1013;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 1021;BA.debugLine="For i = 0 To 15";
{
final int step11 = 1;
final int limit11 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit11 ;_i = _i + step11 ) {
 //BA.debugLineNum = 1023;BA.debugLine="Dim Mask As Int";
_mask = 0;
 //BA.debugLineNum = 1025;BA.debugLine="Mask = 65535 - Bit.ShiftLeft(1, i)";
_mask = (int) (65535-anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_i));
 //BA.debugLineNum = 1027;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 //BA.debugLineNum = 1029;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 }
};
 //BA.debugLineNum = 1037;BA.debugLine="Do While Result.Size < NumberOfCoalitions";
while (_result.getSize()<_numberofcoalitions) {
 //BA.debugLineNum = 1039;BA.debugLine="Dim S As Int";
_s = 0;
 //BA.debugLineNum = 1041;BA.debugLine="S = Rnd(1, 16)";
_s = anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (16));
 //BA.debugLineNum = 1043;BA.debugLine="Dim FeatureOrder As List";
_featureorder = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1045;BA.debugLine="FeatureOrder.Initialize";
_featureorder.Initialize();
 //BA.debugLineNum = 1047;BA.debugLine="For i = 0 To 15";
{
final int step22 = 1;
final int limit22 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit22 ;_i = _i + step22 ) {
 //BA.debugLineNum = 1049;BA.debugLine="FeatureOrder.Add(i)";
_featureorder.Add((Object)(_i));
 }
};
 //BA.debugLineNum = 1053;BA.debugLine="For i = 15 To 1 Step -1";
{
final int step25 = -1;
final int limit25 = (int) (1);
_i = (int) (15) ;
for (;_i >= limit25 ;_i = _i + step25 ) {
 //BA.debugLineNum = 1055;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 1057;BA.debugLine="j = Rnd(0, i + 1)";
_j = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (_i+1));
 //BA.debugLineNum = 1059;BA.debugLine="Dim Temp As Object";
_temp = new Object();
 //BA.debugLineNum = 1061;BA.debugLine="Temp = FeatureOrder.Get(i)";
_temp = _featureorder.Get(_i);
 //BA.debugLineNum = 1063;BA.debugLine="FeatureOrder.Set(i, FeatureOrder.Get(j))";
_featureorder.Set(_i,_featureorder.Get(_j));
 //BA.debugLineNum = 1065;BA.debugLine="FeatureOrder.Set(j, Temp)";
_featureorder.Set(_j,_temp);
 }
};
 //BA.debugLineNum = 1069;BA.debugLine="Dim Mask As Int = 0";
_mask = (int) (0);
 //BA.debugLineNum = 1071;BA.debugLine="For i = 0 To S - 1";
{
final int step34 = 1;
final int limit34 = (int) (_s-1);
_i = (int) (0) ;
for (;_i <= limit34 ;_i = _i + step34 ) {
 //BA.debugLineNum = 1073;BA.debugLine="Dim FeatureIndex As Int";
_featureindex = 0;
 //BA.debugLineNum = 1075;BA.debugLine="FeatureIndex = FeatureOrder.Get(i)";
_featureindex = (int)(BA.ObjectToNumber(_featureorder.Get(_i)));
 //BA.debugLineNum = 1077;BA.debugLine="Mask = Mask + Bit.ShiftLeft(1, FeatureIndex)";
_mask = (int) (_mask+anywheresoftware.b4a.keywords.Common.Bit.ShiftLeft((int) (1),_featureindex));
 }
};
 //BA.debugLineNum = 1081;BA.debugLine="If Used.ContainsKey(Mask) = False Then";
if (_used.ContainsKey((Object)(_mask))==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 1083;BA.debugLine="Used.Put(Mask, True)";
_used.Put((Object)(_mask),(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 1085;BA.debugLine="Result.Add(Mask)";
_result.Add((Object)(_mask));
 };
 }
;
 //BA.debugLineNum = 1091;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1093;BA.debugLine="End Sub";
return null;
}
public static double  _gettargetclassscore(anywheresoftware.b4a.objects.collections.List _raw,int _targetclass) throws Exception{
anywheresoftware.b4a.objects.collections.List _x = null;
int[] _votes = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
 //BA.debugLineNum = 873;BA.debugLine="Private Sub GetTargetClassScore(Raw As List, _";
 //BA.debugLineNum = 876;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 878;BA.debugLine="X = EncodeSVMInput(Raw)";
_x = _encodesvminput(_raw);
 //BA.debugLineNum = 880;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 882;BA.debugLine="Return 0";
if (true) return 0;
 };
 //BA.debugLineNum = 886;BA.debugLine="Dim Votes(7) As Int";
_votes = new int[(int) (7)];
;
 //BA.debugLineNum = 888;BA.debugLine="For p = 0 To 20";
{
final int step7 = 1;
final int limit7 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit7 ;_p = _p + step7 ) {
 //BA.debugLineNum = 890;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 892;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 894;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 896;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 898;BA.debugLine="For f = 0 To 30";
{
final int step12 = 1;
final int limit12 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit12 ;_f = _f + step12 ) {
 //BA.debugLineNum = 900;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_x.Get(_f)));
 }
};
 //BA.debugLineNum = 905;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 907;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 909;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 911;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 913;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 915;BA.debugLine="Votes(i) = Votes(i) + 1";
_votes[_i] = (int) (_votes[_i]+1);
 }else {
 //BA.debugLineNum = 919;BA.debugLine="Votes(j) = Votes(j) + 1";
_votes[_j] = (int) (_votes[_j]+1);
 };
 }
};
 //BA.debugLineNum = 925;BA.debugLine="Return Votes(TargetClass) / 6.0";
if (true) return _votes[_targetclass]/(double)6.0;
 //BA.debugLineNum = 927;BA.debugLine="End Sub";
return 0;
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 49;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 55;BA.debugLine="Private MainScrollView As ScrollView";
mostCurrent._mainscrollview = new anywheresoftware.b4a.objects.ScrollViewWrapper();
 //BA.debugLineNum = 56;BA.debugLine="Private MainPanel As Panel";
mostCurrent._mainpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 58;BA.debugLine="Private Selected As Map";
mostCurrent._selected = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 59;BA.debugLine="Private RadioGroups As Map";
mostCurrent._radiogroups = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 60;BA.debugLine="Private SliderLabels As Map";
mostCurrent._sliderlabels = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 62;BA.debugLine="Private ResultPanel As Panel";
mostCurrent._resultpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 63;BA.debugLine="Private ResultTitle As Label";
mostCurrent._resulttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 64;BA.debugLine="Private ResultScore As Label";
mostCurrent._resultscore = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 65;BA.debugLine="Private ResultBase As Label";
mostCurrent._resultbase = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 66;BA.debugLine="Private ResultSHAP As Label";
mostCurrent._resultshap = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 68;BA.debugLine="Private SHAPPanel As Panel";
mostCurrent._shappanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 70;BA.debugLine="Private PredictButton As Button";
mostCurrent._predictbutton = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 72;BA.debugLine="Private CurrentTop As Int";
_currenttop = 0;
 //BA.debugLineNum = 73;BA.debugLine="Private PageWidth As Int";
_pagewidth = 0;
 //BA.debugLineNum = 75;BA.debugLine="Private BackgroundCount As Int = 1689";
_backgroundcount = (int) (1689);
 //BA.debugLineNum = 77;BA.debugLine="End Sub";
return "";
}
public static String  _loadkernelbackground() throws Exception{
anywheresoftware.b4a.objects.collections.List _lines = null;
int _i = 0;
String _line = "";
String[] _values = null;
anywheresoftware.b4a.objects.collections.List _row = null;
int _j = 0;
 //BA.debugLineNum = 433;BA.debugLine="Public Sub LoadKernelBackground";
 //BA.debugLineNum = 435;BA.debugLine="Try";
try { //BA.debugLineNum = 437;BA.debugLine="BackgroundRows.Initialize";
_backgroundrows.Initialize();
 //BA.debugLineNum = 439;BA.debugLine="Dim Lines As List";
_lines = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 441;BA.debugLine="Lines = File.ReadList( _             File.DirAss";
_lines = anywheresoftware.b4a.keywords.Common.File.ReadList(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"Obesity_KernelSHAP_Background.csv");
 //BA.debugLineNum = 445;BA.debugLine="For i = 1 To Lines.Size - 1";
{
final int step5 = 1;
final int limit5 = (int) (_lines.getSize()-1);
_i = (int) (1) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 447;BA.debugLine="Dim Line As String";
_line = "";
 //BA.debugLineNum = 449;BA.debugLine="Line = Lines.Get(i)";
_line = BA.ObjectToString(_lines.Get(_i));
 //BA.debugLineNum = 451;BA.debugLine="If Line.Trim.Length = 0 Then Continue";
if (_line.trim().length()==0) { 
if (true) continue;};
 //BA.debugLineNum = 453;BA.debugLine="Dim Values() As String";
_values = new String[(int) (0)];
java.util.Arrays.fill(_values,"");
 //BA.debugLineNum = 455;BA.debugLine="Values = Regex.Split(\",\", Line)";
_values = anywheresoftware.b4a.keywords.Common.Regex.Split(",",_line);
 //BA.debugLineNum = 457;BA.debugLine="If Values.Length <> 16 Then";
if (_values.length!=16) { 
 //BA.debugLineNum = 459;BA.debugLine="Log(\"Invalid background row: \" & i)";
anywheresoftware.b4a.keywords.Common.LogImpl("2393242","Invalid background row: "+BA.NumberToString(_i),0);
 //BA.debugLineNum = 461;BA.debugLine="Continue";
if (true) continue;
 };
 //BA.debugLineNum = 465;BA.debugLine="Dim Row As List";
_row = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 467;BA.debugLine="Row.Initialize";
_row.Initialize();
 //BA.debugLineNum = 469;BA.debugLine="For j = 0 To 15";
{
final int step17 = 1;
final int limit17 = (int) (15);
_j = (int) (0) ;
for (;_j <= limit17 ;_j = _j + step17 ) {
 //BA.debugLineNum = 471;BA.debugLine="Row.Add(Values(j).Trim)";
_row.Add((Object)(_values[_j].trim()));
 }
};
 //BA.debugLineNum = 475;BA.debugLine="BackgroundRows.Add(Row)";
_backgroundrows.Add((Object)(_row.getObject()));
 }
};
 //BA.debugLineNum = 479;BA.debugLine="Log(\"Background loaded successfully.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2393262","Background loaded successfully.",0);
 //BA.debugLineNum = 481;BA.debugLine="Log(\"Background samples: \" & BackgroundRows.Size";
anywheresoftware.b4a.keywords.Common.LogImpl("2393264","Background samples: "+BA.NumberToString(_backgroundrows.getSize()),0);
 } 
       catch (Exception e25) {
			processBA.setLastException(e25); //BA.debugLineNum = 485;BA.debugLine="Log(\"Background loading error: \" & LastException";
anywheresoftware.b4a.keywords.Common.LogImpl("2393268","Background loading error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 489;BA.debugLine="End Sub";
return "";
}
public static String  _loadsvmmodel() throws Exception{
anywheresoftware.b4a.objects.collections.JSONParser _parser = null;
String _jsontext = "";
 //BA.debugLineNum = 340;BA.debugLine="Public Sub LoadSVMModel";
 //BA.debugLineNum = 342;BA.debugLine="Try";
try { //BA.debugLineNum = 344;BA.debugLine="Dim Parser As JSONParser";
_parser = new anywheresoftware.b4a.objects.collections.JSONParser();
 //BA.debugLineNum = 345;BA.debugLine="Dim JSONText As String";
_jsontext = "";
 //BA.debugLineNum = 347;BA.debugLine="JSONText = File.ReadString( _             File.D";
_jsontext = anywheresoftware.b4a.keywords.Common.File.ReadString(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"Best_SVM_Obesity.json");
 //BA.debugLineNum = 351;BA.debugLine="Parser.Initialize(JSONText)";
_parser.Initialize(_jsontext);
 //BA.debugLineNum = 353;BA.debugLine="SVMModel = Parser.NextObject";
_svmmodel = _parser.NextObject();
 //BA.debugLineNum = 355;BA.debugLine="SupportVectors = SVMModel.Get(\"support_vectors\")";
_supportvectors = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("support_vectors"))));
 //BA.debugLineNum = 356;BA.debugLine="Dual = SVMModel.Get(\"dual_coef\")";
_dual = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("dual_coef"))));
 //BA.debugLineNum = 357;BA.debugLine="Intercepts = SVMModel.Get(\"intercept\")";
_intercepts = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("intercept"))));
 //BA.debugLineNum = 358;BA.debugLine="Classes = SVMModel.Get(\"classes\")";
_classes = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("classes"))));
 //BA.debugLineNum = 359;BA.debugLine="NSupport = SVMModel.Get(\"n_support\")";
_nsupport = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("n_support"))));
 //BA.debugLineNum = 361;BA.debugLine="NumericMean = SVMModel.Get(\"numeric_mean\")";
_numericmean = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("numeric_mean"))));
 //BA.debugLineNum = 362;BA.debugLine="NumericScale = SVMModel.Get(\"numeric_scale\")";
_numericscale = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("numeric_scale"))));
 //BA.debugLineNum = 364;BA.debugLine="Categories = SVMModel.Get(\"categorical_categorie";
_categories = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_svmmodel.Get((Object)("categorical_categories"))));
 //BA.debugLineNum = 366;BA.debugLine="If SVMModel.Get(\"kernel\") <> \"linear\" Then";
if ((_svmmodel.Get((Object)("kernel"))).equals((Object)("linear")) == false) { 
 //BA.debugLineNum = 368;BA.debugLine="Log(\"Error: Linear SVM required.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131100","Error: Linear SVM required.",0);
 //BA.debugLineNum = 370;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 374;BA.debugLine="If SupportVectors.Size <> 248 Then";
if (_supportvectors.getSize()!=248) { 
 //BA.debugLineNum = 376;BA.debugLine="Log(\"Invalid support vectors.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131108","Invalid support vectors.",0);
 //BA.debugLineNum = 378;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 382;BA.debugLine="If Dual.Size <> 6 Then";
if (_dual.getSize()!=6) { 
 //BA.debugLineNum = 384;BA.debugLine="Log(\"Invalid dual coefficient dimensions.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131116","Invalid dual coefficient dimensions.",0);
 //BA.debugLineNum = 386;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 390;BA.debugLine="If Intercepts.Size <> 21 Then";
if (_intercepts.getSize()!=21) { 
 //BA.debugLineNum = 392;BA.debugLine="Log(\"Invalid intercept dimensions.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131124","Invalid intercept dimensions.",0);
 //BA.debugLineNum = 394;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 398;BA.debugLine="If Classes.Size <> 7 Then";
if (_classes.getSize()!=7) { 
 //BA.debugLineNum = 400;BA.debugLine="Log(\"Invalid number of classes.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131132","Invalid number of classes.",0);
 //BA.debugLineNum = 402;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 406;BA.debugLine="If Categories.Size <> 8 Then";
if (_categories.getSize()!=8) { 
 //BA.debugLineNum = 408;BA.debugLine="Log(\"Invalid categorical information.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131140","Invalid categorical information.",0);
 //BA.debugLineNum = 410;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 414;BA.debugLine="Log(\"SVM model loaded successfully.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2131146","SVM model loaded successfully.",0);
 //BA.debugLineNum = 416;BA.debugLine="Log(\"Support vectors: \" & SupportVectors.Size)";
anywheresoftware.b4a.keywords.Common.LogImpl("2131148","Support vectors: "+BA.NumberToString(_supportvectors.getSize()),0);
 //BA.debugLineNum = 418;BA.debugLine="Log(\"Number of classes: \" & Classes.Size)";
anywheresoftware.b4a.keywords.Common.LogImpl("2131150","Number of classes: "+BA.NumberToString(_classes.getSize()),0);
 } 
       catch (Exception e43) {
			processBA.setLastException(e43); //BA.debugLineNum = 422;BA.debugLine="Log(\"Model loading error: \" & LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("2131154","Model loading error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 426;BA.debugLine="End Sub";
return "";
}
public static String  _predictbutton_click() throws Exception{
anywheresoftware.b4a.objects.collections.List _inputvalues = null;
anywheresoftware.b4a.objects.collections.Map _result = null;
String _targetclass = "";
double _predictionvalue = 0;
double _basevalue = 0;
anywheresoftware.b4a.objects.collections.List _shapvalues = null;
double _shapsum = 0;
 //BA.debugLineNum = 2067;BA.debugLine="Sub PredictButton_Click";
 //BA.debugLineNum = 2069;BA.debugLine="PredictButton.Enabled = False";
mostCurrent._predictbutton.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 2071;BA.debugLine="PredictButton.Text = \"Calculating...\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("Calculating..."));
 //BA.debugLineNum = 2073;BA.debugLine="Try";
try { //BA.debugLineNum = 2075;BA.debugLine="Dim InputValues As List";
_inputvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2077;BA.debugLine="InputValues = BuildInputValues";
_inputvalues = _buildinputvalues();
 //BA.debugLineNum = 2079;BA.debugLine="Dim Result As Map";
_result = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 2081;BA.debugLine="Result = CalculateKernelSHAP( _             Inpu";
_result = _calculatekernelshap(_inputvalues,_backgroundcount);
 //BA.debugLineNum = 2084;BA.debugLine="If Result.ContainsKey(\"error\") Then";
if (_result.ContainsKey((Object)("error"))) { 
 //BA.debugLineNum = 2086;BA.debugLine="ToastMessageShow(Result.Get(\"error\"), True)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence(_result.Get((Object)("error"))),anywheresoftware.b4a.keywords.Common.True);
 }else {
 //BA.debugLineNum = 2090;BA.debugLine="Dim TargetClass As String";
_targetclass = "";
 //BA.debugLineNum = 2092;BA.debugLine="TargetClass = Result.Get(\"target_class\")";
_targetclass = BA.ObjectToString(_result.Get((Object)("target_class")));
 //BA.debugLineNum = 2094;BA.debugLine="Dim PredictionValue As Double";
_predictionvalue = 0;
 //BA.debugLineNum = 2096;BA.debugLine="PredictionValue = Result.Get(\"prediction_value\"";
_predictionvalue = (double)(BA.ObjectToNumber(_result.Get((Object)("prediction_value"))));
 //BA.debugLineNum = 2098;BA.debugLine="Dim BaseValue As Double";
_basevalue = 0;
 //BA.debugLineNum = 2100;BA.debugLine="BaseValue = Result.Get(\"base_value\")";
_basevalue = (double)(BA.ObjectToNumber(_result.Get((Object)("base_value"))));
 //BA.debugLineNum = 2102;BA.debugLine="Dim SHAPValues As List";
_shapvalues = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2104;BA.debugLine="SHAPValues = Result.Get(\"shap_values\")";
_shapvalues = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_result.Get((Object)("shap_values"))));
 //BA.debugLineNum = 2106;BA.debugLine="Dim SHAPSum As Double";
_shapsum = 0;
 //BA.debugLineNum = 2108;BA.debugLine="SHAPSum = Result.Get(\"shap_sum\")";
_shapsum = (double)(BA.ObjectToNumber(_result.Get((Object)("shap_sum"))));
 //BA.debugLineNum = 2110;BA.debugLine="ResultPanel.Visible = True";
mostCurrent._resultpanel.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2112;BA.debugLine="ResultTitle.Text = _                 \"Predicted";
mostCurrent._resulttitle.setText(BA.ObjectToCharSequence("Predicted obesity level: "+_targetclass));
 //BA.debugLineNum = 2115;BA.debugLine="ResultScore.Text = _                 \"Target-cl";
mostCurrent._resultscore.setText(BA.ObjectToCharSequence("Target-class voting score: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_predictionvalue,(int) (1),(int) (3),(int) (3),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2119;BA.debugLine="ResultBase.Text = _                 \"Base value";
mostCurrent._resultbase.setText(BA.ObjectToCharSequence("Base value: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_basevalue,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2123;BA.debugLine="ResultSHAP.Text = _                 \"Sum of SHA";
mostCurrent._resultshap.setText(BA.ObjectToCharSequence("Sum of SHAP values: "+anywheresoftware.b4a.keywords.Common.NumberFormat2(_shapsum,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2127;BA.debugLine="ShowSHAPDetails(SHAPValues)";
_showshapdetails(_shapvalues);
 //BA.debugLineNum = 2129;BA.debugLine="ToastMessageShow(\"Prediction completed.\", False";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Prediction completed."),anywheresoftware.b4a.keywords.Common.False);
 };
 } 
       catch (Exception e30) {
			processBA.setLastException(e30); //BA.debugLineNum = 2135;BA.debugLine="Log(\"Prediction error: \" & LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("21966148","Prediction error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 //BA.debugLineNum = 2137;BA.debugLine="ToastMessageShow( _             \"Prediction erro";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Prediction error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 2142;BA.debugLine="PredictButton.Enabled = True";
mostCurrent._predictbutton.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2144;BA.debugLine="PredictButton.Text = \"PREDICT & EXPLAIN\"";
mostCurrent._predictbutton.setText(BA.ObjectToCharSequence("PREDICT & EXPLAIN"));
 //BA.debugLineNum = 2146;BA.debugLine="End Sub";
return "";
}
public static String  _predictobesity(String _gender,double _age,double _height,double _weight,String _familyhistory,String _favc,double _fcvc,double _ncp,String _caec,String _smoke,double _ch2o,String _scc,double _faf,double _tue,String _calc,String _mtrans) throws Exception{
anywheresoftware.b4a.objects.collections.List _raw = null;
anywheresoftware.b4a.objects.collections.List _x = null;
int[] _votes = null;
int _p = 0;
anywheresoftware.b4a.objects.collections.List _w = null;
double _decision = 0;
int _f = 0;
int _i = 0;
int _j = 0;
int _bestclass = 0;
 //BA.debugLineNum = 752;BA.debugLine="Public Sub PredictObesity( _     Gender As String,";
 //BA.debugLineNum = 770;BA.debugLine="If SVMModel.IsInitialized = False Then";
if (_svmmodel.IsInitialized()==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 772;BA.debugLine="Return \"Model is not loaded\"";
if (true) return "Model is not loaded";
 };
 //BA.debugLineNum = 776;BA.debugLine="Dim Raw As List";
_raw = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 778;BA.debugLine="Raw.Initialize";
_raw.Initialize();
 //BA.debugLineNum = 780;BA.debugLine="Raw.Add(Gender)";
_raw.Add((Object)(_gender));
 //BA.debugLineNum = 781;BA.debugLine="Raw.Add(Age)";
_raw.Add((Object)(_age));
 //BA.debugLineNum = 782;BA.debugLine="Raw.Add(Height)";
_raw.Add((Object)(_height));
 //BA.debugLineNum = 783;BA.debugLine="Raw.Add(Weight)";
_raw.Add((Object)(_weight));
 //BA.debugLineNum = 784;BA.debugLine="Raw.Add(FamilyHistory)";
_raw.Add((Object)(_familyhistory));
 //BA.debugLineNum = 785;BA.debugLine="Raw.Add(FAVC)";
_raw.Add((Object)(_favc));
 //BA.debugLineNum = 786;BA.debugLine="Raw.Add(FCVC)";
_raw.Add((Object)(_fcvc));
 //BA.debugLineNum = 787;BA.debugLine="Raw.Add(NCP)";
_raw.Add((Object)(_ncp));
 //BA.debugLineNum = 788;BA.debugLine="Raw.Add(CAEC)";
_raw.Add((Object)(_caec));
 //BA.debugLineNum = 789;BA.debugLine="Raw.Add(SMOKE)";
_raw.Add((Object)(_smoke));
 //BA.debugLineNum = 790;BA.debugLine="Raw.Add(CH2O)";
_raw.Add((Object)(_ch2o));
 //BA.debugLineNum = 791;BA.debugLine="Raw.Add(SCC)";
_raw.Add((Object)(_scc));
 //BA.debugLineNum = 792;BA.debugLine="Raw.Add(FAF)";
_raw.Add((Object)(_faf));
 //BA.debugLineNum = 793;BA.debugLine="Raw.Add(TUE)";
_raw.Add((Object)(_tue));
 //BA.debugLineNum = 794;BA.debugLine="Raw.Add(CALC)";
_raw.Add((Object)(_calc));
 //BA.debugLineNum = 795;BA.debugLine="Raw.Add(MTRANS)";
_raw.Add((Object)(_mtrans));
 //BA.debugLineNum = 797;BA.debugLine="Dim X As List";
_x = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 799;BA.debugLine="X = EncodeSVMInput(Raw)";
_x = _encodesvminput(_raw);
 //BA.debugLineNum = 801;BA.debugLine="If X.Size <> 31 Then";
if (_x.getSize()!=31) { 
 //BA.debugLineNum = 803;BA.debugLine="Return \"Invalid input\"";
if (true) return "Invalid input";
 };
 //BA.debugLineNum = 807;BA.debugLine="Dim Votes(7) As Int";
_votes = new int[(int) (7)];
;
 //BA.debugLineNum = 809;BA.debugLine="For p = 0 To 20";
{
final int step28 = 1;
final int limit28 = (int) (20);
_p = (int) (0) ;
for (;_p <= limit28 ;_p = _p + step28 ) {
 //BA.debugLineNum = 811;BA.debugLine="Dim W As List";
_w = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 813;BA.debugLine="W = PairWeights.Get(p)";
_w = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_pairweights.Get(_p)));
 //BA.debugLineNum = 815;BA.debugLine="Dim Decision As Double";
_decision = 0;
 //BA.debugLineNum = 817;BA.debugLine="Decision = PairBias.Get(p)";
_decision = (double)(BA.ObjectToNumber(_pairbias.Get(_p)));
 //BA.debugLineNum = 819;BA.debugLine="For f = 0 To 30";
{
final int step33 = 1;
final int limit33 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit33 ;_f = _f + step33 ) {
 //BA.debugLineNum = 821;BA.debugLine="Decision = Decision + _                 W.Get(f";
_decision = _decision+(double)(BA.ObjectToNumber(_w.Get(_f)))*(double)(BA.ObjectToNumber(_x.Get(_f)));
 }
};
 //BA.debugLineNum = 826;BA.debugLine="Dim i As Int";
_i = 0;
 //BA.debugLineNum = 828;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 830;BA.debugLine="i = PairClassI(p)";
_i = _pairclassi[_p];
 //BA.debugLineNum = 832;BA.debugLine="j = PairClassJ(p)";
_j = _pairclassj[_p];
 //BA.debugLineNum = 834;BA.debugLine="If Decision > 0 Then";
if (_decision>0) { 
 //BA.debugLineNum = 836;BA.debugLine="Votes(i) = Votes(i) + 1";
_votes[_i] = (int) (_votes[_i]+1);
 }else {
 //BA.debugLineNum = 840;BA.debugLine="Votes(j) = Votes(j) + 1";
_votes[_j] = (int) (_votes[_j]+1);
 };
 }
};
 //BA.debugLineNum = 846;BA.debugLine="Dim BestClass As Int = 0";
_bestclass = (int) (0);
 //BA.debugLineNum = 848;BA.debugLine="For i = 1 To 6";
{
final int step47 = 1;
final int limit47 = (int) (6);
_i = (int) (1) ;
for (;_i <= limit47 ;_i = _i + step47 ) {
 //BA.debugLineNum = 850;BA.debugLine="If Votes(i) > Votes(BestClass) Then";
if (_votes[_i]>_votes[_bestclass]) { 
 //BA.debugLineNum = 852;BA.debugLine="BestClass = i";
_bestclass = _i;
 };
 }
};
 //BA.debugLineNum = 858;BA.debugLine="For i = 0 To 6";
{
final int step52 = 1;
final int limit52 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit52 ;_i = _i + step52 ) {
 //BA.debugLineNum = 860;BA.debugLine="Log(Classes.Get(i) & \" : \" & Votes(i) & \" votes\"";
anywheresoftware.b4a.keywords.Common.LogImpl("2196716",BA.ObjectToString(_classes.Get(_i))+" : "+BA.NumberToString(_votes[_i])+" votes",0);
 }
};
 //BA.debugLineNum = 864;BA.debugLine="Return Classes.Get(BestClass)";
if (true) return BA.ObjectToString(_classes.Get(_bestclass));
 //BA.debugLineNum = 866;BA.debugLine="End Sub";
return "";
}
public static String  _preparesvmkernelweights() throws Exception{
int[] _offsets = null;
int _i = 0;
int _pairindex = 0;
int _j = 0;
double[] _w = null;
anywheresoftware.b4a.objects.collections.List _coeffrow1 = null;
int _k = 0;
anywheresoftware.b4a.objects.collections.List _svrow = null;
double _coeff = 0;
int _f = 0;
anywheresoftware.b4a.objects.collections.List _coeffrow2 = null;
anywheresoftware.b4a.objects.collections.List _weightlist = null;
 //BA.debugLineNum = 496;BA.debugLine="Public Sub PrepareSVMKernelWeights";
 //BA.debugLineNum = 498;BA.debugLine="Try";
try { //BA.debugLineNum = 500;BA.debugLine="PairWeights.Initialize";
_pairweights.Initialize();
 //BA.debugLineNum = 501;BA.debugLine="PairBias.Initialize";
_pairbias.Initialize();
 //BA.debugLineNum = 503;BA.debugLine="Dim Offsets(8) As Int";
_offsets = new int[(int) (8)];
;
 //BA.debugLineNum = 505;BA.debugLine="Offsets(0) = 0";
_offsets[(int) (0)] = (int) (0);
 //BA.debugLineNum = 507;BA.debugLine="For i = 0 To 6";
{
final int step6 = 1;
final int limit6 = (int) (6);
_i = (int) (0) ;
for (;_i <= limit6 ;_i = _i + step6 ) {
 //BA.debugLineNum = 509;BA.debugLine="Offsets(i + 1) = _                 Offsets(i) +";
_offsets[(int) (_i+1)] = (int) (_offsets[_i]+(double)(BA.ObjectToNumber(_nsupport.Get(_i))));
 }
};
 //BA.debugLineNum = 514;BA.debugLine="Dim PairIndex As Int = 0";
_pairindex = (int) (0);
 //BA.debugLineNum = 516;BA.debugLine="For i = 0 To 5";
{
final int step10 = 1;
final int limit10 = (int) (5);
_i = (int) (0) ;
for (;_i <= limit10 ;_i = _i + step10 ) {
 //BA.debugLineNum = 518;BA.debugLine="For j = i + 1 To 6";
{
final int step11 = 1;
final int limit11 = (int) (6);
_j = (int) (_i+1) ;
for (;_j <= limit11 ;_j = _j + step11 ) {
 //BA.debugLineNum = 520;BA.debugLine="PairClassI(PairIndex) = i";
_pairclassi[_pairindex] = _i;
 //BA.debugLineNum = 521;BA.debugLine="PairClassJ(PairIndex) = j";
_pairclassj[_pairindex] = _j;
 //BA.debugLineNum = 523;BA.debugLine="Dim W(31) As Double";
_w = new double[(int) (31)];
;
 //BA.debugLineNum = 529;BA.debugLine="Dim CoeffRow1 As List";
_coeffrow1 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 531;BA.debugLine="CoeffRow1 = Dual.Get(j - 1)";
_coeffrow1 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dual.Get((int) (_j-1))));
 //BA.debugLineNum = 533;BA.debugLine="For k = Offsets(i) To Offsets(i + 1) - 1";
{
final int step17 = 1;
final int limit17 = (int) (_offsets[(int) (_i+1)]-1);
_k = _offsets[_i] ;
for (;_k <= limit17 ;_k = _k + step17 ) {
 //BA.debugLineNum = 535;BA.debugLine="Dim SVRow As List";
_svrow = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 537;BA.debugLine="SVRow = SupportVectors.Get(k)";
_svrow = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_supportvectors.Get(_k)));
 //BA.debugLineNum = 539;BA.debugLine="Dim Coeff As Double";
_coeff = 0;
 //BA.debugLineNum = 541;BA.debugLine="Coeff = CoeffRow1.Get(k)";
_coeff = (double)(BA.ObjectToNumber(_coeffrow1.Get(_k)));
 //BA.debugLineNum = 543;BA.debugLine="For f = 0 To 30";
{
final int step22 = 1;
final int limit22 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit22 ;_f = _f + step22 ) {
 //BA.debugLineNum = 545;BA.debugLine="W(f) = W(f) + _";
_w[_f] = _w[_f]+_coeff*(double)(BA.ObjectToNumber(_svrow.Get(_f)));
 }
};
 }
};
 //BA.debugLineNum = 556;BA.debugLine="Dim CoeffRow2 As List";
_coeffrow2 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 558;BA.debugLine="CoeffRow2 = Dual.Get(i)";
_coeffrow2 = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_dual.Get(_i)));
 //BA.debugLineNum = 560;BA.debugLine="For k = Offsets(j) To Offsets(j + 1) - 1";
{
final int step28 = 1;
final int limit28 = (int) (_offsets[(int) (_j+1)]-1);
_k = _offsets[_j] ;
for (;_k <= limit28 ;_k = _k + step28 ) {
 //BA.debugLineNum = 562;BA.debugLine="Dim SVRow As List";
_svrow = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 564;BA.debugLine="SVRow = SupportVectors.Get(k)";
_svrow = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(_supportvectors.Get(_k)));
 //BA.debugLineNum = 566;BA.debugLine="Dim Coeff As Double";
_coeff = 0;
 //BA.debugLineNum = 568;BA.debugLine="Coeff = CoeffRow2.Get(k)";
_coeff = (double)(BA.ObjectToNumber(_coeffrow2.Get(_k)));
 //BA.debugLineNum = 570;BA.debugLine="For f = 0 To 30";
{
final int step33 = 1;
final int limit33 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit33 ;_f = _f + step33 ) {
 //BA.debugLineNum = 572;BA.debugLine="W(f) = W(f) + _";
_w[_f] = _w[_f]+_coeff*(double)(BA.ObjectToNumber(_svrow.Get(_f)));
 }
};
 }
};
 //BA.debugLineNum = 583;BA.debugLine="Dim WeightList As List";
_weightlist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 585;BA.debugLine="WeightList.Initialize";
_weightlist.Initialize();
 //BA.debugLineNum = 587;BA.debugLine="For f = 0 To 30";
{
final int step39 = 1;
final int limit39 = (int) (30);
_f = (int) (0) ;
for (;_f <= limit39 ;_f = _f + step39 ) {
 //BA.debugLineNum = 589;BA.debugLine="WeightList.Add(W(f))";
_weightlist.Add((Object)(_w[_f]));
 }
};
 //BA.debugLineNum = 593;BA.debugLine="PairWeights.Add(WeightList)";
_pairweights.Add((Object)(_weightlist.getObject()));
 //BA.debugLineNum = 595;BA.debugLine="PairBias.Add(Intercepts.Get(PairIndex))";
_pairbias.Add(_intercepts.Get(_pairindex));
 //BA.debugLineNum = 597;BA.debugLine="PairIndex = PairIndex + 1";
_pairindex = (int) (_pairindex+1);
 }
};
 }
};
 //BA.debugLineNum = 603;BA.debugLine="Log(\"SVM pairwise weights prepared.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2458859","SVM pairwise weights prepared.",0);
 //BA.debugLineNum = 605;BA.debugLine="Log(\"Number of classifiers: \" & PairWeights.Size";
anywheresoftware.b4a.keywords.Common.LogImpl("2458861","Number of classifiers: "+BA.NumberToString(_pairweights.getSize()),0);
 } 
       catch (Exception e50) {
			processBA.setLastException(e50); //BA.debugLineNum = 609;BA.debugLine="Log(\"SVM weight preparation error: \" & LastExcep";
anywheresoftware.b4a.keywords.Common.LogImpl("2458865","SVM weight preparation error: "+BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 613;BA.debugLine="End Sub";
return "";
}

public static void initializeProcessGlobals() {
    
    if (main.processGlobalsRun == false) {
	    main.processGlobalsRun = true;
		try {
		        main._process_globals();
starter._process_globals();
		
        } catch (Exception e) {
			throw new RuntimeException(e);
		}
    }
}public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 15;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 21;BA.debugLine="Private SVMModel As Map";
_svmmodel = new anywheresoftware.b4a.objects.collections.Map();
 //BA.debugLineNum = 22;BA.debugLine="Private SupportVectors As List";
_supportvectors = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 23;BA.debugLine="Private Dual As List";
_dual = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 24;BA.debugLine="Private Intercepts As List";
_intercepts = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 25;BA.debugLine="Private Classes As List";
_classes = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 26;BA.debugLine="Private NSupport As List";
_nsupport = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 28;BA.debugLine="Private NumericMean As List";
_numericmean = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 29;BA.debugLine="Private NumericScale As List";
_numericscale = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 30;BA.debugLine="Private Categories As List";
_categories = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 36;BA.debugLine="Private BackgroundRows As List";
_backgroundrows = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 38;BA.debugLine="Private PairWeights As List";
_pairweights = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 39;BA.debugLine="Private PairBias As List";
_pairbias = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 41;BA.debugLine="Private PairClassI(21) As Int";
_pairclassi = new int[(int) (21)];
;
 //BA.debugLineNum = 42;BA.debugLine="Private PairClassJ(21) As Int";
_pairclassj = new int[(int) (21)];
;
 //BA.debugLineNum = 44;BA.debugLine="Private SHAPCoalitionCount As Int = 256";
_shapcoalitioncount = (int) (256);
 //BA.debugLineNum = 46;BA.debugLine="End Sub";
return "";
}
public static String  _rb_checkedchange(boolean _checked) throws Exception{
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _rb = null;
String[] _parts = null;
String _feature = "";
String _value = "";
anywheresoftware.b4a.objects.collections.List _grouplist = null;
int _i = 0;
anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper _otherrb = null;
 //BA.debugLineNum = 1826;BA.debugLine="Sub rb_CheckedChange(Checked As Boolean)";
 //BA.debugLineNum = 1829;BA.debugLine="If Checked = False Then Return";
if (_checked==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 1831;BA.debugLine="Dim RB As RadioButton";
_rb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1832;BA.debugLine="RB = Sender";
_rb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 1834;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 1835;BA.debugLine="Parts = Regex.Split(\"\\|\", RB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_rb.getTag()));
 //BA.debugLineNum = 1837;BA.debugLine="If Parts.Length <> 2 Then Return";
if (_parts.length!=2) { 
if (true) return "";};
 //BA.debugLineNum = 1839;BA.debugLine="Dim Feature As String";
_feature = "";
 //BA.debugLineNum = 1840;BA.debugLine="Feature = Parts(0)";
_feature = _parts[(int) (0)];
 //BA.debugLineNum = 1842;BA.debugLine="Dim Value As String";
_value = "";
 //BA.debugLineNum = 1843;BA.debugLine="Value = Parts(1)";
_value = _parts[(int) (1)];
 //BA.debugLineNum = 1845;BA.debugLine="If RadioGroups.ContainsKey(Feature) = False Then";
if (mostCurrent._radiogroups.ContainsKey((Object)(_feature))==anywheresoftware.b4a.keywords.Common.False) { 
if (true) return "";};
 //BA.debugLineNum = 1851;BA.debugLine="Selected.Put(Feature, Value)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_value));
 //BA.debugLineNum = 1857;BA.debugLine="Dim GroupList As List";
_grouplist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1858;BA.debugLine="GroupList = RadioGroups.Get(Feature)";
_grouplist = (anywheresoftware.b4a.objects.collections.List) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.collections.List(), (java.util.List)(mostCurrent._radiogroups.Get((Object)(_feature))));
 //BA.debugLineNum = 1860;BA.debugLine="For i = 0 To GroupList.Size - 1";
{
final int step15 = 1;
final int limit15 = (int) (_grouplist.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit15 ;_i = _i + step15 ) {
 //BA.debugLineNum = 1862;BA.debugLine="Dim OtherRB As RadioButton";
_otherrb = new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper();
 //BA.debugLineNum = 1863;BA.debugLine="OtherRB = GroupList.Get(i)";
_otherrb = (anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.CompoundButtonWrapper.RadioButtonWrapper(), (android.widget.RadioButton)(_grouplist.Get(_i)));
 //BA.debugLineNum = 1865;BA.debugLine="If OtherRB <> RB Then";
if ((_otherrb).equals(_rb) == false) { 
 //BA.debugLineNum = 1867;BA.debugLine="If OtherRB.Checked = True Then";
if (_otherrb.getChecked()==anywheresoftware.b4a.keywords.Common.True) { 
 //BA.debugLineNum = 1868;BA.debugLine="OtherRB.Checked = False";
_otherrb.setChecked(anywheresoftware.b4a.keywords.Common.False);
 };
 };
 }
};
 //BA.debugLineNum = 1875;BA.debugLine="Log(\"Selected feature: \" & Feature)";
anywheresoftware.b4a.keywords.Common.LogImpl("21703985","Selected feature: "+_feature,0);
 //BA.debugLineNum = 1876;BA.debugLine="Log(\"Selected value: \" & Value)";
anywheresoftware.b4a.keywords.Common.LogImpl("21703986","Selected value: "+_value,0);
 //BA.debugLineNum = 1878;BA.debugLine="End Sub";
return "";
}
public static String  _sb_valuechanged(int _value,boolean _userchanged) throws Exception{
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
String[] _parts = null;
String _feature = "";
int _minvalue = 0;
int _scale = 0;
double _actualvalue = 0;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
 //BA.debugLineNum = 1967;BA.debugLine="Sub sb_ValueChanged(Value As Int, UserChanged As B";
 //BA.debugLineNum = 1969;BA.debugLine="Dim SB As SeekBar";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
 //BA.debugLineNum = 1971;BA.debugLine="SB = Sender";
_sb = (anywheresoftware.b4a.objects.SeekBarWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.SeekBarWrapper(), (android.widget.SeekBar)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 1973;BA.debugLine="Dim Parts() As String";
_parts = new String[(int) (0)];
java.util.Arrays.fill(_parts,"");
 //BA.debugLineNum = 1975;BA.debugLine="Parts = Regex.Split(\"\\|\", SB.Tag)";
_parts = anywheresoftware.b4a.keywords.Common.Regex.Split("\\|",BA.ObjectToString(_sb.getTag()));
 //BA.debugLineNum = 1977;BA.debugLine="If Parts.Length <> 3 Then Return";
if (_parts.length!=3) { 
if (true) return "";};
 //BA.debugLineNum = 1979;BA.debugLine="Dim Feature As String";
_feature = "";
 //BA.debugLineNum = 1981;BA.debugLine="Feature = Parts(0)";
_feature = _parts[(int) (0)];
 //BA.debugLineNum = 1983;BA.debugLine="Dim MinValue As Int";
_minvalue = 0;
 //BA.debugLineNum = 1985;BA.debugLine="MinValue = Parts(1)";
_minvalue = (int)(Double.parseDouble(_parts[(int) (1)]));
 //BA.debugLineNum = 1987;BA.debugLine="Dim Scale As Int";
_scale = 0;
 //BA.debugLineNum = 1989;BA.debugLine="Scale = Parts(2)";
_scale = (int)(Double.parseDouble(_parts[(int) (2)]));
 //BA.debugLineNum = 1991;BA.debugLine="Dim ActualValue As Double";
_actualvalue = 0;
 //BA.debugLineNum = 1993;BA.debugLine="ActualValue = Value + MinValue";
_actualvalue = _value+_minvalue;
 //BA.debugLineNum = 1995;BA.debugLine="If Scale = 1 Then";
if (_scale==1) { 
 //BA.debugLineNum = 1997;BA.debugLine="ActualValue = ActualValue / 10";
_actualvalue = _actualvalue/(double)10;
 };
 //BA.debugLineNum = 2001;BA.debugLine="Selected.Put(Feature, ActualValue)";
mostCurrent._selected.Put((Object)(_feature),(Object)(_actualvalue));
 //BA.debugLineNum = 2003;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2005;BA.debugLine="L = SliderLabels.Get(Feature)";
_l = (anywheresoftware.b4a.objects.LabelWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.LabelWrapper(), (android.widget.TextView)(mostCurrent._sliderlabels.Get((Object)(_feature))));
 //BA.debugLineNum = 2007;BA.debugLine="L.Text = NumberFormat2( _         ActualValue, 1,";
_l.setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_actualvalue,(int) (1),_scale,_scale,anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2010;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _selectbackgroundsamples(int _count) throws Exception{
anywheresoftware.b4a.objects.collections.List _selectedrows = null;
anywheresoftware.b4a.objects.collections.List _indices = null;
int _i = 0;
int _j = 0;
Object _temp = null;
int _n = 0;
int _index = 0;
 //BA.debugLineNum = 934;BA.debugLine="Private Sub SelectBackgroundSamples(Count As Int)";
 //BA.debugLineNum = 936;BA.debugLine="Dim SelectedRows As List";
_selectedrows = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 938;BA.debugLine="SelectedRows.Initialize";
_selectedrows.Initialize();
 //BA.debugLineNum = 940;BA.debugLine="Dim Indices As List";
_indices = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 942;BA.debugLine="Indices.Initialize";
_indices.Initialize();
 //BA.debugLineNum = 944;BA.debugLine="For i = 0 To BackgroundRows.Size - 1";
{
final int step5 = 1;
final int limit5 = (int) (_backgroundrows.getSize()-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 946;BA.debugLine="Indices.Add(i)";
_indices.Add((Object)(_i));
 }
};
 //BA.debugLineNum = 952;BA.debugLine="For i = Indices.Size - 1 To 1 Step -1";
{
final int step8 = -1;
final int limit8 = (int) (1);
_i = (int) (_indices.getSize()-1) ;
for (;_i >= limit8 ;_i = _i + step8 ) {
 //BA.debugLineNum = 954;BA.debugLine="Dim j As Int";
_j = 0;
 //BA.debugLineNum = 956;BA.debugLine="j = Rnd(0, i + 1)";
_j = anywheresoftware.b4a.keywords.Common.Rnd((int) (0),(int) (_i+1));
 //BA.debugLineNum = 958;BA.debugLine="Dim Temp As Object";
_temp = new Object();
 //BA.debugLineNum = 960;BA.debugLine="Temp = Indices.Get(i)";
_temp = _indices.Get(_i);
 //BA.debugLineNum = 962;BA.debugLine="Indices.Set(i, Indices.Get(j))";
_indices.Set(_i,_indices.Get(_j));
 //BA.debugLineNum = 964;BA.debugLine="Indices.Set(j, Temp)";
_indices.Set(_j,_temp);
 }
};
 //BA.debugLineNum = 968;BA.debugLine="Dim N As Int";
_n = 0;
 //BA.debugLineNum = 970;BA.debugLine="N = Min(Count, Indices.Size)";
_n = (int) (anywheresoftware.b4a.keywords.Common.Min(_count,_indices.getSize()));
 //BA.debugLineNum = 972;BA.debugLine="For i = 0 To N - 1";
{
final int step18 = 1;
final int limit18 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit18 ;_i = _i + step18 ) {
 //BA.debugLineNum = 974;BA.debugLine="Dim Index As Int";
_index = 0;
 //BA.debugLineNum = 976;BA.debugLine="Index = Indices.Get(i)";
_index = (int)(BA.ObjectToNumber(_indices.Get(_i)));
 //BA.debugLineNum = 978;BA.debugLine="SelectedRows.Add(BackgroundRows.Get(Index))";
_selectedrows.Add(_backgroundrows.Get(_index));
 }
};
 //BA.debugLineNum = 982;BA.debugLine="Return SelectedRows";
if (true) return _selectedrows;
 //BA.debugLineNum = 984;BA.debugLine="End Sub";
return null;
}
public static String  _showshapdetails(anywheresoftware.b4a.objects.collections.List _shapvalues) throws Exception{
int _i = 0;
anywheresoftware.b4a.objects.collections.List _featurelist = null;
double _maxabs = 0;
double _v = 0;
int _top = 0;
anywheresoftware.b4a.objects.LabelWrapper _title = null;
anywheresoftware.b4a.objects.LabelWrapper _info = null;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
String _signtext = "";
int _trackwidth = 0;
anywheresoftware.b4a.objects.PanelWrapper _track = null;
int _center = 0;
anywheresoftware.b4a.objects.PanelWrapper _axis = null;
int _barmaxwidth = 0;
int _barwidth = 0;
anywheresoftware.b4a.objects.PanelWrapper _bar = null;
 //BA.debugLineNum = 2153;BA.debugLine="Sub ShowSHAPDetails(SHAPValues As List)";
 //BA.debugLineNum = 2159;BA.debugLine="For i = SHAPPanel.NumberOfViews - 1 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (mostCurrent._shappanel.getNumberOfViews()-1) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 2161;BA.debugLine="SHAPPanel.RemoveViewAt(i)";
mostCurrent._shappanel.RemoveViewAt(_i);
 }
};
 //BA.debugLineNum = 2169;BA.debugLine="Dim FeatureList As List";
_featurelist = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 2171;BA.debugLine="FeatureList = Array As String( _         \"Gender\"";
_featurelist = anywheresoftware.b4a.keywords.Common.ArrayToList(new String[]{"Gender","Age","Height","Weight","Family history","FAVC","FCVC","NCP","CAEC","SMOKE","CH2O","SCC","FAF","TUE","CALC","MTRANS"});
 //BA.debugLineNum = 2193;BA.debugLine="Dim MaxAbs As Double = 0";
_maxabs = 0;
 //BA.debugLineNum = 2195;BA.debugLine="For i = 0 To 15";
{
final int step7 = 1;
final int limit7 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 2197;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 2199;BA.debugLine="V = Abs(SHAPValues.Get(i))";
_v = anywheresoftware.b4a.keywords.Common.Abs((double)(BA.ObjectToNumber(_shapvalues.Get(_i))));
 //BA.debugLineNum = 2201;BA.debugLine="If V > MaxAbs Then";
if (_v>_maxabs) { 
 //BA.debugLineNum = 2203;BA.debugLine="MaxAbs = V";
_maxabs = _v;
 };
 }
};
 //BA.debugLineNum = 2209;BA.debugLine="If MaxAbs = 0 Then";
if (_maxabs==0) { 
 //BA.debugLineNum = 2211;BA.debugLine="MaxAbs = 1";
_maxabs = 1;
 };
 //BA.debugLineNum = 2219;BA.debugLine="SHAPPanel.Top = ResultPanel.Top + ResultPanel.Hei";
mostCurrent._shappanel.setTop((int) (mostCurrent._resultpanel.getTop()+mostCurrent._resultpanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 2221;BA.debugLine="SHAPPanel.Left = 15dip";
mostCurrent._shappanel.setLeft(anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)));
 //BA.debugLineNum = 2223;BA.debugLine="SHAPPanel.Width = PageWidth - 30dip";
mostCurrent._shappanel.setWidth((int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))));
 //BA.debugLineNum = 2225;BA.debugLine="SHAPPanel.Visible = True";
mostCurrent._shappanel.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 2227;BA.debugLine="Dim Top As Int = 10dip";
_top = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10));
 //BA.debugLineNum = 2233;BA.debugLine="Dim Title As Label";
_title = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2235;BA.debugLine="Title.Initialize(\"\")";
_title.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2237;BA.debugLine="Title.Text = \"SHAP FEATURE CONTRIBUTIONS\"";
_title.setText(BA.ObjectToCharSequence("SHAP FEATURE CONTRIBUTIONS"));
 //BA.debugLineNum = 2239;BA.debugLine="Title.TextSize = 17";
_title.setTextSize((float) (17));
 //BA.debugLineNum = 2241;BA.debugLine="Title.TextColor = Colors.RGB(25, 75, 135)";
_title.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (75),(int) (135)));
 //BA.debugLineNum = 2243;BA.debugLine="Title.Gravity = Gravity.CENTER";
_title.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 2245;BA.debugLine="SHAPPanel.AddView(Title, _         10dip, Top, Pa";
mostCurrent._shappanel.AddView((android.view.View)(_title.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 2248;BA.debugLine="Top = Top + 45dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45)));
 //BA.debugLineNum = 2254;BA.debugLine="Dim Info As Label";
_info = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2256;BA.debugLine="Info.Initialize(\"\")";
_info.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2258;BA.debugLine="Info.Text = \"Green: positive contribution | Red:";
_info.setText(BA.ObjectToCharSequence("Green: positive contribution | Red: negative contribution"));
 //BA.debugLineNum = 2260;BA.debugLine="Info.TextSize = 10";
_info.setTextSize((float) (10));
 //BA.debugLineNum = 2262;BA.debugLine="Info.TextColor = Colors.Gray";
_info.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 2264;BA.debugLine="SHAPPanel.AddView(Info, _         10dip, Top, Pag";
mostCurrent._shappanel.AddView((android.view.View)(_info.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2267;BA.debugLine="Top = Top + 32dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32)));
 //BA.debugLineNum = 2273;BA.debugLine="For i = 0 To 15";
{
final int step37 = 1;
final int limit37 = (int) (15);
_i = (int) (0) ;
for (;_i <= limit37 ;_i = _i + step37 ) {
 //BA.debugLineNum = 2275;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 2277;BA.debugLine="V = SHAPValues.Get(i)";
_v = (double)(BA.ObjectToNumber(_shapvalues.Get(_i)));
 //BA.debugLineNum = 2279;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 2281;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2283;BA.debugLine="Dim SignText As String";
_signtext = "";
 //BA.debugLineNum = 2285;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 2287;BA.debugLine="SignText = \"+\"";
_signtext = "+";
 }else {
 //BA.debugLineNum = 2291;BA.debugLine="SignText = \"\"";
_signtext = "";
 };
 //BA.debugLineNum = 2295;BA.debugLine="L.Text = FeatureList.Get(i) & \" : \" & _";
_l.setText(BA.ObjectToCharSequence(BA.ObjectToString(_featurelist.Get(_i))+" : "+_signtext+anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False)));
 //BA.debugLineNum = 2298;BA.debugLine="L.TextSize = 12";
_l.setTextSize((float) (12));
 //BA.debugLineNum = 2300;BA.debugLine="L.TextColor = Colors.DarkGray";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2302;BA.debugLine="SHAPPanel.AddView(L, _             10dip, Top, P";
mostCurrent._shappanel.AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,(int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (50))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (23)));
 //BA.debugLineNum = 2305;BA.debugLine="Top = Top + 25dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25)));
 //BA.debugLineNum = 2311;BA.debugLine="Dim TrackWidth As Int";
_trackwidth = 0;
 //BA.debugLineNum = 2313;BA.debugLine="TrackWidth = PageWidth - 60dip";
_trackwidth = (int) (_pagewidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60)));
 //BA.debugLineNum = 2315;BA.debugLine="Dim Track As Panel";
_track = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2317;BA.debugLine="Track.Initialize(\"\")";
_track.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2319;BA.debugLine="Track.Color = Colors.RGB(230, 233, 238)";
_track.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (230),(int) (233),(int) (238)));
 //BA.debugLineNum = 2321;BA.debugLine="SHAPPanel.AddView(Track, _             10dip, To";
mostCurrent._shappanel.AddView((android.view.View)(_track.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_top,_trackwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 //BA.debugLineNum = 2328;BA.debugLine="Dim Center As Int";
_center = 0;
 //BA.debugLineNum = 2330;BA.debugLine="Center = TrackWidth / 2";
_center = (int) (_trackwidth/(double)2);
 //BA.debugLineNum = 2332;BA.debugLine="Dim Axis As Panel";
_axis = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2334;BA.debugLine="Axis.Initialize(\"\")";
_axis.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2336;BA.debugLine="Axis.Color = Colors.DarkGray";
_axis.setColor(anywheresoftware.b4a.keywords.Common.Colors.DarkGray);
 //BA.debugLineNum = 2338;BA.debugLine="Track.AddView(Axis, _             Center, 0, 1di";
_track.AddView((android.view.View)(_axis.getObject()),_center,(int) (0),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 //BA.debugLineNum = 2345;BA.debugLine="Dim BarMaxWidth As Int";
_barmaxwidth = 0;
 //BA.debugLineNum = 2347;BA.debugLine="BarMaxWidth = Center - 2dip";
_barmaxwidth = (int) (_center-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (2)));
 //BA.debugLineNum = 2349;BA.debugLine="Dim BarWidth As Int";
_barwidth = 0;
 //BA.debugLineNum = 2351;BA.debugLine="BarWidth = Abs(V) / MaxAbs * BarMaxWidth";
_barwidth = (int) (anywheresoftware.b4a.keywords.Common.Abs(_v)/(double)_maxabs*_barmaxwidth);
 //BA.debugLineNum = 2353;BA.debugLine="If BarWidth < 1dip And Abs(V) > 0 Then";
if (_barwidth<anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1)) && anywheresoftware.b4a.keywords.Common.Abs(_v)>0) { 
 //BA.debugLineNum = 2355;BA.debugLine="BarWidth = 1dip";
_barwidth = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1));
 };
 //BA.debugLineNum = 2359;BA.debugLine="If BarWidth > BarMaxWidth Then";
if (_barwidth>_barmaxwidth) { 
 //BA.debugLineNum = 2361;BA.debugLine="BarWidth = BarMaxWidth";
_barwidth = _barmaxwidth;
 };
 //BA.debugLineNum = 2365;BA.debugLine="Dim Bar As Panel";
_bar = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 2367;BA.debugLine="Bar.Initialize(\"\")";
_bar.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 2369;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 2371;BA.debugLine="Bar.Color = Colors.RGB(35, 160, 100)";
_bar.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (160),(int) (100)));
 //BA.debugLineNum = 2373;BA.debugLine="Track.AddView(Bar, _                 Center + 1";
_track.AddView((android.view.View)(_bar.getObject()),(int) (_center+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1))),(int) (0),_barwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 }else {
 //BA.debugLineNum = 2378;BA.debugLine="Bar.Color = Colors.RGB(220, 75, 75)";
_bar.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (75),(int) (75)));
 //BA.debugLineNum = 2380;BA.debugLine="Track.AddView(Bar, _                 Center - B";
_track.AddView((android.view.View)(_bar.getObject()),(int) (_center-_barwidth),(int) (0),_barwidth,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (9)));
 };
 //BA.debugLineNum = 2385;BA.debugLine="Top = Top + 18dip";
_top = (int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (18)));
 }
};
 //BA.debugLineNum = 2389;BA.debugLine="SHAPPanel.Height = Top + 15dip";
mostCurrent._shappanel.setHeight((int) (_top+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15))));
 //BA.debugLineNum = 2391;BA.debugLine="MainPanel.Height = SHAPPanel.Top + SHAPPanel.Heig";
mostCurrent._mainpanel.setHeight((int) (mostCurrent._shappanel.getTop()+mostCurrent._shappanel.getHeight()+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))));
 //BA.debugLineNum = 2393;BA.debugLine="MainScrollView.Panel.Height = MainPanel.Height";
mostCurrent._mainscrollview.getPanel().setHeight(mostCurrent._mainpanel.getHeight());
 //BA.debugLineNum = 2395;BA.debugLine="End Sub";
return "";
}
public static anywheresoftware.b4a.objects.collections.List  _solvelinearsystem(double[][] _a,double[] _b,int _n) throws Exception{
anywheresoftware.b4a.objects.collections.List _result = null;
int _k = 0;
int _maxrow = 0;
double _maxvalue = 0;
int _i = 0;
int _j = 0;
double _temp = 0;
double _tempb = 0;
double _pivot = 0;
double _factor = 0;
 //BA.debugLineNum = 1189;BA.debugLine="Private Sub SolveLinearSystem(A(,) As Double, _";
 //BA.debugLineNum = 1192;BA.debugLine="Dim Result As List";
_result = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 1194;BA.debugLine="Result.Initialize";
_result.Initialize();
 //BA.debugLineNum = 1196;BA.debugLine="For k = 0 To N - 1";
{
final int step3 = 1;
final int limit3 = (int) (_n-1);
_k = (int) (0) ;
for (;_k <= limit3 ;_k = _k + step3 ) {
 //BA.debugLineNum = 1198;BA.debugLine="Dim MaxRow As Int = k";
_maxrow = _k;
 //BA.debugLineNum = 1200;BA.debugLine="Dim MaxValue As Double";
_maxvalue = 0;
 //BA.debugLineNum = 1202;BA.debugLine="MaxValue = Abs(A(k, k))";
_maxvalue = anywheresoftware.b4a.keywords.Common.Abs(_a[_k][_k]);
 //BA.debugLineNum = 1204;BA.debugLine="For i = k + 1 To N - 1";
{
final int step7 = 1;
final int limit7 = (int) (_n-1);
_i = (int) (_k+1) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 1206;BA.debugLine="If Abs(A(i, k)) > MaxValue Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_a[_i][_k])>_maxvalue) { 
 //BA.debugLineNum = 1208;BA.debugLine="MaxValue = Abs(A(i, k))";
_maxvalue = anywheresoftware.b4a.keywords.Common.Abs(_a[_i][_k]);
 //BA.debugLineNum = 1210;BA.debugLine="MaxRow = i";
_maxrow = _i;
 };
 }
};
 //BA.debugLineNum = 1216;BA.debugLine="If MaxValue < 0.000000000001 Then";
if (_maxvalue<0.000000000001) { 
 //BA.debugLineNum = 1218;BA.debugLine="Log(\"Singular matrix in KernelSHAP.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("2983069","Singular matrix in KernelSHAP.",0);
 //BA.debugLineNum = 1220;BA.debugLine="Return Result";
if (true) return _result;
 };
 //BA.debugLineNum = 1228;BA.debugLine="If MaxRow <> k Then";
if (_maxrow!=_k) { 
 //BA.debugLineNum = 1230;BA.debugLine="For j = k To N - 1";
{
final int step18 = 1;
final int limit18 = (int) (_n-1);
_j = _k ;
for (;_j <= limit18 ;_j = _j + step18 ) {
 //BA.debugLineNum = 1232;BA.debugLine="Dim Temp As Double";
_temp = 0;
 //BA.debugLineNum = 1234;BA.debugLine="Temp = A(k, j)";
_temp = _a[_k][_j];
 //BA.debugLineNum = 1236;BA.debugLine="A(k, j) = A(MaxRow, j)";
_a[_k][_j] = _a[_maxrow][_j];
 //BA.debugLineNum = 1238;BA.debugLine="A(MaxRow, j) = Temp";
_a[_maxrow][_j] = _temp;
 }
};
 //BA.debugLineNum = 1242;BA.debugLine="Dim TempB As Double";
_tempb = 0;
 //BA.debugLineNum = 1244;BA.debugLine="TempB = B(k)";
_tempb = _b[_k];
 //BA.debugLineNum = 1246;BA.debugLine="B(k) = B(MaxRow)";
_b[_k] = _b[_maxrow];
 //BA.debugLineNum = 1248;BA.debugLine="B(MaxRow) = TempB";
_b[_maxrow] = _tempb;
 };
 //BA.debugLineNum = 1256;BA.debugLine="Dim Pivot As Double";
_pivot = 0;
 //BA.debugLineNum = 1258;BA.debugLine="Pivot = A(k, k)";
_pivot = _a[_k][_k];
 //BA.debugLineNum = 1260;BA.debugLine="For j = k To N - 1";
{
final int step31 = 1;
final int limit31 = (int) (_n-1);
_j = _k ;
for (;_j <= limit31 ;_j = _j + step31 ) {
 //BA.debugLineNum = 1262;BA.debugLine="A(k, j) = A(k, j) / Pivot";
_a[_k][_j] = _a[_k][_j]/(double)_pivot;
 }
};
 //BA.debugLineNum = 1266;BA.debugLine="B(k) = B(k) / Pivot";
_b[_k] = _b[_k]/(double)_pivot;
 //BA.debugLineNum = 1272;BA.debugLine="For i = 0 To N - 1";
{
final int step35 = 1;
final int limit35 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit35 ;_i = _i + step35 ) {
 //BA.debugLineNum = 1274;BA.debugLine="If i <> k Then";
if (_i!=_k) { 
 //BA.debugLineNum = 1276;BA.debugLine="Dim Factor As Double";
_factor = 0;
 //BA.debugLineNum = 1278;BA.debugLine="Factor = A(i, k)";
_factor = _a[_i][_k];
 //BA.debugLineNum = 1280;BA.debugLine="For j = k To N - 1";
{
final int step39 = 1;
final int limit39 = (int) (_n-1);
_j = _k ;
for (;_j <= limit39 ;_j = _j + step39 ) {
 //BA.debugLineNum = 1282;BA.debugLine="A(i, j) = A(i, j) - _";
_a[_i][_j] = _a[_i][_j]-_factor*_a[_k][_j];
 }
};
 //BA.debugLineNum = 1287;BA.debugLine="B(i) = B(i) - Factor * B(k)";
_b[_i] = _b[_i]-_factor*_b[_k];
 };
 }
};
 }
};
 //BA.debugLineNum = 1295;BA.debugLine="For i = 0 To N - 1";
{
final int step46 = 1;
final int limit46 = (int) (_n-1);
_i = (int) (0) ;
for (;_i <= limit46 ;_i = _i + step46 ) {
 //BA.debugLineNum = 1297;BA.debugLine="Result.Add(B(i))";
_result.Add((Object)(_b[_i]));
 }
};
 //BA.debugLineNum = 1301;BA.debugLine="Return Result";
if (true) return _result;
 //BA.debugLineNum = 1303;BA.debugLine="End Sub";
return null;
}
}
