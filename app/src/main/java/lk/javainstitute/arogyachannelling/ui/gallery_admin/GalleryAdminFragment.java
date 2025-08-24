package lk.javainstitute.arogyachannelling.ui.gallery_admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.arogyachannelling.AddDoctorActivity;
import lk.javainstitute.arogyachannelling.R;
import lk.javainstitute.arogyachannelling.databinding.FragmentGalleryAdminBinding;


class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private List<GalleryAdminFragment.Doctor> doctorList;

    public DoctorAdapter(List<GalleryAdminFragment.Doctor> doctorList) {
        this.doctorList = doctorList;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_item, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        GalleryAdminFragment.Doctor doctor = doctorList.get(position);
        holder.textViewDoc.setText(doctor.getDoctor());
        holder.textViewSpecial.setText(doctor.getSpecialization());
        holder.textViewDate.setText(doctor.getDate());
        holder.textViewTime.setText(doctor.getTime());
        holder.textViewFee.setText(doctor.getFee());
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    public static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDoc, textViewSpecial, textViewDate, textViewTime, textViewFee;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDoc = itemView.findViewById(R.id.textViewDoc);
            textViewSpecial = itemView.findViewById(R.id.textViewSpecial);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewFee = itemView.findViewById(R.id.textViewFee);
        }
    }
}

public class GalleryAdminFragment extends Fragment {

    private FragmentGalleryAdminBinding binding;
    private RecyclerView doctorRecyclerView;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGalleryAdminBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize RecyclerView
        doctorRecyclerView = binding.doctorRecyclerView;
        doctorRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        doctorList = new ArrayList<>();
        doctorAdapter = new DoctorAdapter(doctorList);
        doctorRecyclerView.setAdapter(doctorAdapter);

        // Fetch data from Firestore
        fetchDoctorData();

        Button addButton = binding.addButton;
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), AddDoctorActivity.class);
                startActivity(intent);
            }
        });

        return root;
    }

    private void fetchDoctorData() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference doctorRef = db.collection("doctor");

        doctorRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                doctorList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String doctor = document.getString("name");
                    String specialization = document.getString("specialization");
                    String date = document.getString("date");
                    String time = document.getString("time");
                    String fee = document.getString("fee");

                    Doctor doctorItem = new Doctor(doctor, specialization, date, time, fee);
                    doctorList.add(doctorItem);
                }
                doctorAdapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public class Doctor {
        private String doctor, specialization, date, time, fee;

        public Doctor(String doctor, String specialization, String date, String time, String fee) {
            this.doctor = doctor;
            this.specialization = specialization;
            this.date = date;
            this.time = time;
            this.fee = fee;
        }

        public String getDoctor() { return doctor; }
        public String getSpecialization() { return specialization; }
        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getFee() { return fee; }
    }

}

