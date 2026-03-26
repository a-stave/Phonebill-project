package edu.pdx.cs.joy.astave;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void launchAddCall(View view) {
        Intent intent = new Intent(this, AddCall.class);
        startActivity(intent);
    }

    public void launchSearch(View view) {
        Intent intent = new Intent(this, SearchCalls.class);
        startActivity(intent);
    }

    public void exitApp(View view) {
        Toast.makeText(this, "Exit app", Toast.LENGTH_LONG).show();
        finish();
    }

    public void launchHelp(View view) {
        Intent intent = new Intent(this, Readme.class);
        startActivity(intent);
    }
}