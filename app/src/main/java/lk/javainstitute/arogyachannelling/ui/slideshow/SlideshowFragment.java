package lk.javainstitute.arogyachannelling.ui.slideshow;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import lk.javainstitute.arogyachannelling.R;
import lk.javainstitute.arogyachannelling.databinding.FragmentSlideshowBinding;

public class SlideshowFragment extends Fragment {

    private FragmentSlideshowBinding binding;
    private RecyclerView userRecyclerView;
    private UserAdapter userAdapter;
    private List<User> userList;

    class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

        private List<User> userList;

        public UserAdapter(List<User> userList) {
            this.userList = userList;
        }

        @NonNull
        @Override
        public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_item, parent, false);
            return new UserViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
            User user = userList.get(position);
            holder.textViewFname.setText(user.getFname());
            holder.textViewLname.setText(user.getLname());
            holder.textMobile.setText(user.getMobile());
        }

        @Override
        public int getItemCount() {
            return userList.size();
        }

        public class UserViewHolder extends RecyclerView.ViewHolder {
            TextView textViewFname, textViewLname, textMobile;

            public UserViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewFname = itemView.findViewById(R.id.textViewFname);
                textViewLname = itemView.findViewById(R.id.textViewLname);
                textMobile = itemView.findViewById(R.id.textMobile);
            }
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSlideshowBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize RecyclerView
        userRecyclerView = binding.userRecyclerView;
        userRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList);
        userRecyclerView.setAdapter(userAdapter);

        // Fetch data from Firestore
        fetchUserData();

        return root;
    }

    private void fetchUserData() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference userRef = db.collection("user");

        userRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                userList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String fname = document.getString("fname");
                    String lname = document.getString("lname");
                    String mobile = document.getString("mobile");

                    User user = new User(fname, lname, mobile);
                    userList.add(user);
                }
                userAdapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public class User {
        private String fname, lname, mobile;

        public User(String fname, String lname, String mobile) {
            this.fname = fname;
            this.lname = lname;
            this.mobile = mobile;
        }

        public String getFname() { return fname; }
        public String getLname() { return lname; }
        public String getMobile() { return mobile; }
    }

}
