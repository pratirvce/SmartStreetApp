package com.example.pratibha.smartstreetapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class Redirect extends Activity {
@Override
protected void onCreate(Bundle savedInstanceState) {
	super.onCreate(savedInstanceState);
	SessionManager.end(this);
	Intent intent = new Intent(this, LoginActivity.class);
	intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
	startActivity(intent);
	finish();
}
}
