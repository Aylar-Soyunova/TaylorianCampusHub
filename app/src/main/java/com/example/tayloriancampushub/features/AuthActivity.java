package com.example.tayloriancampushub.features;


import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import com.google.android.material.textfield.TextInputEditText;

import com.example.tayloriancampushub.MainActivity;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.models.User;

public class AuthActivity extends AppCompatActivity {
    public static final String EXTRA_REGISTER="register";
    public static final String EXTRA_CONTINUE_ACTION="continue_action";
    public static final String EXTRA_CONTINUE_ID="continue_id";
    public static final String CONTINUE_APPLY_JOB="apply_job";
    public static final String CONTINUE_APPLY_BOOTH="apply_booth";
    private boolean registerMode,passwordVisible;
    private DatabaseHelper db;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db=new DatabaseHelper(this);
        if(SessionManager.isLoggedIn(this)){User current=db.getUserById(SessionManager.userId(this));if(current!=null&&"Active".equalsIgnoreCase(current.getAccountStatus())){route(current.getRole());return;}SessionManager.clear(this);}
        registerMode=getIntent().getBooleanExtra(EXTRA_REGISTER,false);
        showScreen();
    }

    private void showScreen(){
        setContentView(registerMode?R.layout.activity_register:R.layout.activity_login);
        View root = findViewById(registerMode ? R.id.root_activity_register : R.id.root_activity_login);
        final int baseTop = root.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), baseTop + topInset, view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
        if(registerMode) bindRegistration(); else bindLogin();
    }

    private void bindLogin(){
        TextInputEditText email=findViewById(R.id.loginEmail),password=findViewById(R.id.loginPassword);
        findViewById(R.id.loginButton).setOnClickListener(v->{
            clearErrors(email,password);
            String e=value(email),p=value(password);
            if(e.isEmpty()){UiMessages.showError(this, "Enter your email");return;}
            if(!Patterns.EMAIL_ADDRESS.matcher(e).matches()){UiMessages.showError(this, "Enter a valid email address");return;}
            if(p.isEmpty()){UiMessages.showError(this, "Enter your password");return;}
            if(!db.isEmailRegistered(e)){UiMessages.showError(this,"No account found for this email. Tap Register to create one.");return;}
            User user=db.authenticateUser(e,p);
            if(user==null){UiMessages.showError(this,"Incorrect password, or this account is not active.");return;}
            SessionManager.save(this,user);route(user.getRole());
        });
        findViewById(R.id.loginRegister).setOnClickListener(v->{registerMode=true;showScreen();});
        TextView visibility=findViewById(R.id.passwordVisibility);visibility.setOnClickListener(v->{passwordVisible=!passwordVisible;password.setInputType(passwordVisible?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);password.setSelection(password.length());visibility.setText(passwordVisible?"Hide password":"Show password");});
    }

    private void bindRegistration(){
        findViewById(R.id.registerBack).setOnClickListener(v->{registerMode=false;showScreen();});
        TextInputEditText name=findViewById(R.id.registerFullName),email=findViewById(R.id.registerEmail),password=findViewById(R.id.registerPassword),confirm=findViewById(R.id.registerConfirmPassword);
        findViewById(R.id.registerButton).setOnClickListener(v->{
            clearErrors(name,email,password,confirm);
            String n=value(name),e=value(email),p=value(password),c=value(confirm);
            if(n.isEmpty()){UiMessages.showError(this, "Enter your full name");return;}
            if(e.isEmpty()||!Patterns.EMAIL_ADDRESS.matcher(e).matches()){UiMessages.showError(this, "Enter a valid email address");return;}
            if(p.length()<8||!p.matches(".*[A-Za-z].*")||!p.matches(".*\\d.*")){UiMessages.showError(this, "Use at least 8 characters with a letter and a number");return;}
            if(!p.equals(c)){UiMessages.showError(this, "Passwords do not match");return;}
            CheckBox terms=findViewById(R.id.registerTerms);
            if(!terms.isChecked()){UiMessages.showError(this, "Please accept the Terms and Privacy Policy");return;}
            RadioGroup roles=findViewById(R.id.registerRoleSelector);
            if(roles.getCheckedRadioButtonId()==-1){UiMessages.showError(this,"Select Student or Booth Owner.");return;}
            String role=roles.getCheckedRadioButtonId()==R.id.registerRoleBoothOwner?SessionManager.OWNER:SessionManager.STUDENT;
            long id=db.insertUser(n,e,p,role);
            if(id<0){UiMessages.showError(this, "An account with this email already exists");return;}
            User user=db.getUserById((int)id);
            if(user==null){UiMessages.showError(this,"Account was saved, but could not be loaded. Please log in.");registerMode=false;showScreen();return;}
            SessionManager.save(this,user);Toast.makeText(this,"Account created.",Toast.LENGTH_SHORT).show();route(role);
        });
        findViewById(R.id.registerLogin).setOnClickListener(v->{registerMode=false;showScreen();});
    }

    private boolean continuePendingApplication(String role) {
        String action = getIntent().getStringExtra(EXTRA_CONTINUE_ACTION);
        if (action == null) return false;
        int itemId = getIntent().getIntExtra(EXTRA_CONTINUE_ID, -1);
        if (itemId <= 0) {
            UiMessages.showError(this, "The application could not be resumed.");
            return false;
        }

        Intent next = null;
        if (CONTINUE_APPLY_JOB.equals(action)) {
            if (SessionManager.sameRole(role, SessionManager.STUDENT)) {
                next = new Intent(this, ApplyJobActivity.class);
                next.putExtra(JobDetailsActivity.EXTRA_JOB_ID, itemId);
            } else {
                UiMessages.showError(this, "Job applications require a student account.");
            }
        } else if (CONTINUE_APPLY_BOOTH.equals(action)) {
            if (SessionManager.sameRole(role, SessionManager.STUDENT) || SessionManager.sameRole(role, SessionManager.OWNER)) {
                next = new Intent(this, BoothApplicationActivity.class);
                next.putExtra(BoothApplicationActivity.EXTRA_EVENT_ID, itemId);
            }
        }

        if (next == null) return false;
        startActivity(next);
        finish();
        return true;
    }
    private void route(String role){
        if (continuePendingApplication(role)) return;
        Class<?> target;
        if(SessionManager.sameRole(role,SessionManager.STUDENT))target=MainActivity.class;
        else if(SessionManager.sameRole(role,SessionManager.OWNER))target=BoothOwnerDashboardActivity.class;
        else if(SessionManager.sameRole(role,SessionManager.ORGANIZER))target=OrganizerDashboardActivity.class;
        else if(SessionManager.sameRole(role,SessionManager.ADMIN))target=AdminDashboardActivity.class;
        else {SessionManager.clear(this);UiMessages.showError(this,"This account has an unsupported role.");return;}
        Intent i=new Intent(this,target);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();
    }
    private static String value(TextInputEditText e){return e.getText()==null?"":e.getText().toString().trim();}
    private static void clearErrors(TextInputEditText... fields){for(TextInputEditText f:fields)f.setError(null);}
}




