package lk.javainstitute.arogyachannelling.ui.gallery;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import lk.javainstitute.arogyachannelling.R;
import lk.javainstitute.arogyachannelling.databinding.FragmentGalleryBinding;
import lk.javainstitute.arogyachannelling.databinding.AppoinmentLayoutViewBinding; // Adjust the import for your layout binding

import java.util.ArrayList;

class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private ArrayList<GalleryFragment.Appointment> appointmentsList;

    public AppointmentAdapter(ArrayList<GalleryFragment.Appointment> appointmentsList) {
        this.appointmentsList = appointmentsList;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate your custom appointment layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.appoinment_layout_view, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        // Get the current appointment
        GalleryFragment.Appointment currentAppointment = appointmentsList.get(position);

        // Bind the data to the views in your layout
        holder.doctorName.setText(currentAppointment.doctor);
        holder.doctorSpecilazion.setText(currentAppointment.specialization);
        holder.appoinmentDate.setText(currentAppointment.date);
        holder.appoinmentTime.setText(currentAppointment.time);
    }

    @Override
    public int getItemCount() {
        return appointmentsList.size();
    }

    // ViewHolder class for the RecyclerView
    public class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView doctorName, doctorSpecilazion, appoinmentDate, appoinmentTime;

        public AppointmentViewHolder(View itemView) {
            super(itemView);
            doctorName = itemView.findViewById(R.id.doctorName);
            doctorSpecilazion = itemView.findViewById(R.id.doctorSpecilazion);
            appoinmentDate = itemView.findViewById(R.id.appoinmentDate);
            appoinmentTime = itemView.findViewById(R.id.appoinmentTime);
        }
    }
}

public class GalleryFragment extends Fragment {

    private FragmentGalleryBinding binding;
    private FirebaseFirestore firestore;
    private SharedPreferences sharedPreferences;
    private RecyclerView appointmentRecyclerView;
    private AppointmentAdapter appointmentAdapter;
    private ArrayList<Appointment> appointmentsList;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentGalleryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize the RecyclerView
        appointmentRecyclerView = binding.appoinmentRecyclerView;
        appointmentRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        appointmentsList = new ArrayList<>();
        appointmentAdapter = new AppointmentAdapter(appointmentsList);
        appointmentRecyclerView.setAdapter(appointmentAdapter);

        // Initialize Firebase and SharedPreferences
        firestore = FirebaseFirestore.getInstance();
        sharedPreferences = getActivity().getSharedPreferences("UserPrefs", getContext().MODE_PRIVATE);

        // Get the mobile number from SharedPreferences
        String mobile = sharedPreferences.getString("mobile", "");

        // Query Firebase Firestore for appointments matching the mobile number
        firestore.collection("appointment")
                .whereEqualTo("mobile", mobile)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            // Extract the fields from the Firestore document
                            String doctor = document.getString("doctor");
                            String specialization = document.getString("specialization");
                            String date = document.getString("date");
                            String time = document.getString("time");

                            // Create an appointment object and add it to the list
                            appointmentsList.add(new Appointment(doctor, specialization, date, time));
                        }
                        // Notify the adapter to update the RecyclerView
                        appointmentAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle any errors
                });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Appointment data model class
    public static class Appointment {
        String doctor;
        String specialization;
        String date;
        String time;

        public Appointment(String doctor, String specialization, String date, String time) {
            this.doctor = doctor;
            this.specialization = specialization;
            this.date = date;
            this.time = time;
        }
    }

    // Adapter class for the RecyclerView
}
