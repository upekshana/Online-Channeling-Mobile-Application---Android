package lk.javainstitute.arogyachannelling.ui.home;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lk.javainstitute.arogyachannelling.HomeActivity;
import lk.javainstitute.arogyachannelling.R;
import lk.javainstitute.arogyachannelling.databinding.FragmentHomeBinding;
import lk.javainstitute.arogyachannelling.ui.gallery.GalleryFragment;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class HomeFragment extends Fragment {

    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                        Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                        if (serializable instanceof PHResponse) {
                            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                            String msg = response.isSuccess() ? "Payment Success: " + response.getData() : "Payment Failed: " + response;

                            NotificationManager notificationManager = getContext().getSystemService(NotificationManager.class);

                            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){

                                NotificationChannel notificationChannel = new NotificationChannel(
                                        "C1",
                                        "Channel1",
                                        NotificationManager.IMPORTANCE_DEFAULT
                                );

                                notificationManager.createNotificationChannel(notificationChannel);
                            }

                            Intent intent = new Intent(getContext(), HomeActivity.class);
                            intent.setAction("NAVIGATE_TO_GALLERY");
                            PendingIntent pendingIntent = PendingIntent.getActivity(
                                    getContext(),
                                    100,
                                    intent,
                                    PendingIntent.FLAG_IMMUTABLE
                            );

                            NotificationCompat.Action action = new NotificationCompat.Action.Builder(
                                    R.drawable.baseline_chat_24,
                                    "View",
                                    pendingIntent
                            ).build();

                            Notification notification = new NotificationCompat.Builder(getContext(),"C1")
                                    .setContentTitle("Notification")
                                    .setContentText("Appointment booked successfully")
                                    .setSmallIcon(R.drawable.baseline_chat_24)
                                    .addAction(action)
                                    .build();

                            notificationManager.notify(1,notification);

                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Toast.makeText(getContext(), "User canceled the request", Toast.LENGTH_LONG).show();
                }
            }
    );

    private FragmentHomeBinding binding;
    private Spinner spinner1, spinner2, spinner3, spinner4;
    private List<String> specializations, names, dates, times;
    private ArrayAdapter<String> specializationAdapter, nameAdapter, dateAdapter, timeAdapter;
    private String fname, lname, mobile, fee;
    private FirebaseFirestore db;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        db = FirebaseFirestore.getInstance();
        spinner1 = binding.spinner1;
        spinner2 = binding.spinner2;
        spinner3 = binding.spinner3;
        spinner4 = binding.spinner4;

        specializations = new ArrayList<>();
        names = new ArrayList<>();
        dates = new ArrayList<>();
        times = new ArrayList<>();

        loadSpecializations();
        setupSpinnerListeners();

        Button payButton = binding.button10;
        payButton.setOnClickListener(view -> {
            SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            String mobile = sp.getString("mobile", null);


            if (mobile != null) {
                db.collection("user")
                        .whereEqualTo("mobile", mobile)
                        .get()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                DocumentSnapshot userDoc = task.getResult().getDocuments().get(0);
                                String fname = userDoc.getString("fname");
                                String lname = userDoc.getString("lname");

                                // Get selected values from spinners
                                String specialization = spinner1.getSelectedItem().toString();
                                String doctor = spinner2.getSelectedItem().toString();
                                String date = spinner3.getSelectedItem().toString();
                                String time = spinner4.getSelectedItem().toString();
                                String fee = binding.textFee.getText().toString();

                                // Generate unique order ID
                                String order_id = "ORDER_" + System.currentTimeMillis();

                                // Launch payment with stored details
                                initiatePayment(order_id, fname, lname, mobile, specialization, doctor, date, time, fee);

                                // Store order details in Firestore
                                saveOrderToFirestore(order_id, fname, lname, mobile, specialization, doctor, date, time, fee);
                            } else {
                                Toast.makeText(getContext(), "User not found!", Toast.LENGTH_SHORT).show();
                            }
                        });
            } else {
                Toast.makeText(getContext(), "No mobile number found in preferences!", Toast.LENGTH_SHORT).show();
            }
        });

        return root;
    }

    private void loadSpecializations() {
        db.collection("doctor").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Set<String> uniqueSpecializations = new HashSet<>();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String specialization = document.getString("specialization");
                    if (specialization != null) {
                        uniqueSpecializations.add(specialization);
                    }
                }
                specializations.clear();
                specializations.addAll(uniqueSpecializations);
                specializationAdapter = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner_item, specializations);
                spinner1.setAdapter(specializationAdapter);
            }
        });
    }

    private void loadDoctorsBySpecialization(String specialization) {
        db.collection("doctor")
                .whereEqualTo("specialization", specialization)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Set<String> uniqueNames = new HashSet<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String name = document.getString("name");
                            if (name != null) {
                                uniqueNames.add(name);
                            }
                        }
                        names.clear();
                        names.addAll(uniqueNames);
                        nameAdapter = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner_item, names);
                        nameAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinner2.setAdapter(nameAdapter);
                    }
                });
    }

    private void loadDatesAndTimesByDoctor(String doctorName) {
        db.collection("doctor")
                .whereEqualTo("name", doctorName)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Set<String> uniqueDates = new HashSet<>();
                        Set<String> uniqueTimes = new HashSet<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String date = document.getString("date");
                            String time = document.getString("time");
                            fee = document.getString("fee");
                            if (date != null) {
                                uniqueDates.add(date);
                            }
                            if (time != null) {
                                uniqueTimes.add(time);
                            }
                        }
                        dates.clear();
                        times.clear();
                        dates.addAll(uniqueDates);
                        times.addAll(uniqueTimes);

                        dateAdapter = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner_item, dates);
                        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinner3.setAdapter(dateAdapter);

                        timeAdapter = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner_item, times);
                        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinner4.setAdapter(timeAdapter);

                        TextView textFee = binding.textFee;
                        textFee.setText(fee);
                    }
                });
    }

    private void loadTimesByDoctorAndDate(String doctorName, String date) {
        db.collection("doctor")
                .whereEqualTo("name", doctorName)
                .whereEqualTo("date", date)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Set<String> uniqueTimes = new HashSet<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String time = document.getString("time");
                            if (time != null) {
                                uniqueTimes.add(time);
                            }
                        }
                        times.clear();
                        times.addAll(uniqueTimes);
                        timeAdapter = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner_item, times);
                        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinner4.setAdapter(timeAdapter);
                    }
                });
    }

    private void setupSpinnerListeners() {
        spinner1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSpecialization = specializations.get(position);
                loadDoctorsBySpecialization(selectedSpecialization);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDoctor = names.get(position);
                loadDatesAndTimesByDoctor(selectedDoctor);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinner3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDate = dates.get(position);
                String selectedDoctor = spinner2.getSelectedItem().toString();
                loadTimesByDoctorAndDate(selectedDoctor, selectedDate);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void initiatePayment(String order_id, String fname, String lname, String mobile, String specialization, String doctor, String date, String time, String fee) {
        InitRequest req = new InitRequest();
        req.setMerchantId("1221854");
        req.setCurrency("LKR");
        req.setAmount(Double.parseDouble(fee)); // Convert fee to double
        req.setOrderId(order_id);
        req.setItemsDescription(specialization + " - " + doctor);

        req.getCustomer().setFirstName(fname);
        req.getCustomer().setLastName(lname);
        req.getCustomer().setEmail(mobile + "@example.com"); // Placeholder email
        req.getCustomer().setPhone(mobile);
        req.getCustomer().getAddress().setAddress("No.1, Kandy Road");
        req.getCustomer().getAddress().setCity("Kandy");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        Intent intent = new Intent(getContext(), PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
        payHereLauncher.launch(intent);
    }

    private void saveOrderToFirestore(String order_id, String fname, String lname, String mobile, String specialization, String doctor, String date, String time, String fee) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

//        Toast.makeText(getContext(), fname, Toast.LENGTH_SHORT).show();

        // Create order data map
        HashMap<String, Object> orderData = new HashMap<>();
        orderData.put("order_id", order_id);
        orderData.put("fname", fname);
        orderData.put("lname", lname);
        orderData.put("mobile", mobile);
        orderData.put("specialization", specialization);
        orderData.put("doctor", doctor);
        orderData.put("date", date);
        orderData.put("time", time);
        orderData.put("fee", fee);
        orderData.put("order_status", "Pending");

        db.collection("appointment")
                .document(order_id)
                .set(orderData)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Order successfully added!"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error adding order", e));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
