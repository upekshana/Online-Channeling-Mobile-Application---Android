package lk.javainstitute.arogyachannelling.ui.home_admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import lk.javainstitute.arogyachannelling.databinding.FragmentHomeAdminBinding;

public class HomeAdminFragment extends Fragment {

    private FragmentHomeAdminBinding binding;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeAdminBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        db = FirebaseFirestore.getInstance();

        fetchUserCount();
        fetchDoctorCount();
        fetchAppointmentCount();

        return root;
    }

    private void fetchUserCount() {
        db.collection("user").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            binding.userCount.setText(String.valueOf(count));
                        }
                    } else {
                        Log.e("HomeAdminFragment", "Error fetching user count", task.getException());
                    }
                });
    }

    private void fetchDoctorCount() {
        db.collection("doctor").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            binding.doctorCount.setText(String.valueOf(count));
                        }
                    } else {
                        Log.e("HomeAdminFragment", "Error fetching doctor count", task.getException());
                    }
                });
    }

    private void fetchAppointmentCount() {
        db.collection("appointment").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            binding.appointmentCount.setText(String.valueOf(count));
                        }
                    } else {
                        Log.e("HomeAdminFragment", "Error fetching appointment count", task.getException());
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}