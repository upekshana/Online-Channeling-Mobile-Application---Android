//package lk.javainstitute.arogyachannelling;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//import com.google.firebase.firestore.FirebaseFirestore;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public class AddDoctorActivity extends AppCompatActivity {
//
//    private EditText editTextName, editTextSpecial, editTextDate, editTextTime, editTextFee;
//    private FirebaseFirestore db;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_add_doctor);
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//
//        // Initialize Firebase Firestore
//        db = FirebaseFirestore.getInstance();
//
//        // Link UI components
//        editTextName = findViewById(R.id.editTextName);
//        editTextSpecial = findViewById(R.id.editTextSpecial);
//        editTextDate = findViewById(R.id.editTextDate);
//        editTextTime = findViewById(R.id.editTextTime);
//        editTextFee = findViewById(R.id.editTextFee);
//        Button addDoctorButton = findViewById(R.id.addDoctorButton);
//
//        // Set OnClickListener for Add Doctor Button
//        addDoctorButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                addDoctorToFirestore();
//            }
//        });
//    }
//
//    private void addDoctorToFirestore() {
//        String name = editTextName.getText().toString().trim();
//        String specialization = editTextSpecial.getText().toString().trim();
//        String date = editTextDate.getText().toString().trim();
//        String time = editTextTime.getText().toString().trim();
//        String fee = editTextFee.getText().toString().trim();
//
//        // Validate input fields
//        if (name.isEmpty() || specialization.isEmpty() || date.isEmpty() || time.isEmpty() || fee.isEmpty()) {
//            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Create a doctor object
//        Map<String, Object> doctor = new HashMap<>();
//        doctor.put("name", name);
//        doctor.put("specialization", specialization);
//        doctor.put("date", date);
//        doctor.put("time", time);
//        doctor.put("fee", fee);
//
//        // Add to Firestore
//        db.collection("doctor")
//                .add(doctor)
//                .addOnSuccessListener(documentReference -> {
//                    Toast.makeText(AddDoctorActivity.this, "Doctor added successfully", Toast.LENGTH_SHORT).show();
//                    // Redirect to GalleryAdminFragment
//                    finish(); // Closes the current activity
//                })
//                .addOnFailureListener(e -> Toast.makeText(AddDoctorActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
//    }
//}

package lk.javainstitute.arogyachannelling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import lk.javainstitute.arogyachannelling.ui.gallery_admin.GalleryAdminFragment;

public class AddDoctorActivity extends AppCompatActivity {

    private EditText editTextName, editTextSpecial, editTextDate, editTextTime, editTextFee;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_doctor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        editTextName = findViewById(R.id.editTextName);
        editTextSpecial = findViewById(R.id.editTextSpecial);
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);
        editTextFee = findViewById(R.id.editTextFee);
        Button addDoctorButton = findViewById(R.id.addDoctorButton);

        addDoctorButton.setOnClickListener(view -> addDoctorToFirestore());
    }

    private void addDoctorToFirestore() {
        String name = editTextName.getText().toString().trim();
        String specialization = editTextSpecial.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        String time = editTextTime.getText().toString().trim();
        String fee = editTextFee.getText().toString().trim();

        if (name.isEmpty() || specialization.isEmpty() || date.isEmpty() || time.isEmpty() || fee.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> doctor = new HashMap<>();
        doctor.put("name", name);
        doctor.put("specialization", specialization);
        doctor.put("date", date);
        doctor.put("time", time);
        doctor.put("fee", fee);

        db.collection("doctor").add(doctor)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AddDoctorActivity.this, "Doctor added successfully", Toast.LENGTH_SHORT).show();
                    redirectToGalleryAdmin();
                })
                .addOnFailureListener(e -> Toast.makeText(AddDoctorActivity.this, "Failed to add doctor", Toast.LENGTH_SHORT).show());
    }

    private void redirectToGalleryAdmin() {
        Intent intent = new Intent(AddDoctorActivity.this, GalleryAdminFragment.class);
        intent.putExtra("fragment", "GalleryAdminFragment");
        startActivity(intent);
        finish();
    }
}
