package lk.javainstitute.arogyachannelling;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class AdminSignInActivity extends AppCompatActivity {

    boolean isFlip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("status", false);
        if (isLoggedIn) {
            startActivity(new Intent(AdminSignInActivity.this, AdminPanelActivity.class));
            finish(); // Prevent going back to SignInActivity
        }

        EditText editTextMobile = findViewById(R.id.editTextMobile2);
        EditText editTextPassword = findViewById(R.id.editTextPassword2);

        Button button6 = findViewById(R.id.button6);
        button6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String mobile = editTextMobile.getText().toString();
                String password = editTextPassword.getText().toString();

                if (mobile.isEmpty()){
                    Toast.makeText(AdminSignInActivity.this, "Please enter your mobile number", Toast.LENGTH_LONG).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
                }else {
                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                    firestore.collection("admin")
                            .where(
                                    Filter.and(
                                            Filter.equalTo("mobile",mobile),
                                            Filter.equalTo("password",password))
                            )
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    SharedPreferences sp = getSharedPreferences("lk.javainstitute.arogyachannelling.data", Context.MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sp.edit();
                                    editor.putString("mobile",mobile);
                                    editor.putString("password",password);
                                    editor.putBoolean("status",true);
                                    editor.apply();

                                    Intent intent = new Intent(AdminSignInActivity.this, AdminPanelActivity.class);
                                    startActivity(intent);
                                    finish();
                                }
                            });
                }
            }
        });

        SensorManager sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        Sensor sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent sensorEvent) {
                float values[] = sensorEvent.values;
                float z = values[2];

                if(z<-9 && !isFlip){
                    editTextMobile.setText("");
                    editTextPassword.setText("");
                    editTextMobile.requestFocus();
                    isFlip = true;
                }
                if(z>9 && isFlip){
                    isFlip = false;
                }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int i) {

            }
        };

        sensorManager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_NORMAL);
    }
}