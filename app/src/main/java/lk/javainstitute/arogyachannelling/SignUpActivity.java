package lk.javainstitute.arogyachannelling;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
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

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class SignUpActivity extends AppCompatActivity {

    boolean isFlip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText editTextmobile = findViewById(R.id.editTextMobile);
        EditText editTextfname = findViewById(R.id.editTextFname);
        EditText editTextlname = findViewById(R.id.editTextLname);
        EditText editTextPassword = findViewById(R.id.editTextPassword);

        Button button3 = findViewById(R.id.button3);
        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String mobile = editTextmobile.getText().toString();
                String fname = editTextfname.getText().toString();
                String lname = editTextlname.getText().toString();
                String password = editTextPassword.getText().toString();

                if (mobile.isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Please enter your mobile number", Toast.LENGTH_LONG).show();
                } else if (fname.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Please enter your first name", Toast.LENGTH_LONG).show();
                } else if (lname.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Please enter your last name", Toast.LENGTH_LONG).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Please enter your password", Toast.LENGTH_LONG).show();
                }else {
                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                    HashMap<String, Object> document = new HashMap<>();
                    document.put("mobile", mobile);
                    document.put("fname", fname);
                    document.put("lname", lname);
                    document.put("password", password);

                    firestore.collection("user").add(document)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    Log.i("arogyalog", "User document successfully written!");
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Log.i("arogyalog", "Error writing User document");
                                }
                            });

                    Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                    startActivity(intent);
                }
            }
        });

        Button button4 = findViewById(R.id.button4);
        button4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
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
                    editTextmobile.setText("");
                    editTextfname.setText("");
                    editTextlname.setText("");
                    editTextPassword.setText("");
                    editTextmobile.requestFocus();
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