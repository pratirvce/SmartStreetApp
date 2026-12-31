package com.example.pratibha.smartstreetapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Signup extends Activity {

DatabaseHelper helper = new DatabaseHelper(this);
@Override
protected void onCreate(Bundle savedInstanceState) {
	super.onCreate(savedInstanceState);
	setContentView(R.layout.signup);
	Button reg = (Button) findViewById(R.id.register);
	
	
	reg.setOnClickListener(new OnClickListener() {
		
		@Override
		public void onClick(View v) {
			EditText name = (EditText) findViewById(R.id.Sname);
			EditText email = (EditText) findViewById(R.id.email);
			EditText username = (EditText) findViewById(R.id.username);
			EditText password = (EditText) findViewById(R.id.Spassword);
			EditText conpass = (EditText) findViewById(R.id.conpass);
					
			String namestr = name.getText().toString();
			String emailstr = email.getText().toString();
			String userstr = username.getText().toString();
			String passstr = password.getText().toString();
			String constr = conpass.getText().toString();
			if(userstr.length() == 0 || namestr.length() == 0 || emailstr.length() == 0)
			{
				Toast.makeText(getBaseContext(), "Name, email, and username are required", Toast.LENGTH_SHORT).show();
				return;
			}
			if(!SessionManager.isPasswordValid(passstr))
			{
				Toast.makeText(getBaseContext(), "Use at least 8 characters with a letter and a number", Toast.LENGTH_SHORT).show();
				return;
			}
			if(passstr.equals(constr))
			{
				Toast.makeText(getBaseContext(), "Registration Successful", Toast.LENGTH_SHORT).show();
				Contact c = new Contact();
				c.setName(namestr);
				c.setEmail(emailstr);
				c.setUname(userstr);
				c.setPass(PasswordHasher.hash(passstr));
				helper.insertContact(c);
				SessionManager.start(Signup.this, userstr);
				Intent i = new Intent(Signup.this,MainActivity.class);
				startActivity(i);
				finish();
				
			}
			else
				Toast.makeText(getBaseContext(), "Passwords don't match", Toast.LENGTH_SHORT).show();
			
			
		}
	});
			
}
}
