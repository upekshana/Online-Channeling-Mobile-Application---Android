//package lk.javainstitute.arogyachannelling;
//
//import android.os.Bundle;
//
//import androidx.activity.EdgeToEdge;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//import com.github.mikephil.charting.animation.Easing;
//import com.github.mikephil.charting.charts.BarChart;
//import com.github.mikephil.charting.data.BarData;
//import com.github.mikephil.charting.data.BarDataSet;
//import com.github.mikephil.charting.data.BarEntry;
//
//import java.util.ArrayList;
//
//public class ChartActivity extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_chart);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//
//        BarChart barChart1 = findViewById(R.id.barChart1);
//
//        ArrayList<BarEntry> barEntryArrayList = new ArrayList<>();
//        barEntryArrayList.add(new BarEntry());
//        barEntryArrayList.add(new BarEntry(10,60));
//        barEntryArrayList.add(new BarEntry(20,10));
//        barEntryArrayList.add(new BarEntry(30,40));
//
//        BarDataSet barDataSet = new BarDataSet(barEntryArrayList,"Marks");
//
//        ArrayList<Integer> colorArrayList = new ArrayList<>();
//        colorArrayList.add(getColor(R.color.bar1));
//        colorArrayList.add(getColor(R.color.bar2));
//        colorArrayList.add(getColor(R.color.bar3));
//        colorArrayList.add(getColor(R.color.bar4));
//        barDataSet.setColors(colorArrayList);
//
//        BarData barData = new BarData();
//        barData.addDataSet(barDataSet);
//
//        barData.setBarWidth(8);
//
//        barChart1.setPinchZoom(false);
//        barChart1.setScaleEnabled(false);
//        barChart1.animateY(2000, Easing.EaseInCubic);
//        barChart1.setDescription(null);
//        barChart1.setFitBars(true);
//
//        barChart1.setData(barData);
//        barChart1.invalidate();
//    }
//}

package lk.javainstitute.arogyachannelling;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ChartActivity extends AppCompatActivity {

    private BarChart barChart1;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chart);

        // Handle insets for modern UI
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        barChart1 = findViewById(R.id.barChart1);
        db = FirebaseFirestore.getInstance();

        loadChartData();
    }

    private void loadChartData() {
        CollectionReference appointmentsRef = db.collection("appointment");
        appointmentsRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Map<String, Integer> doctorCountMap = new HashMap<>();

                // Count occurrences of each doctor
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String doctorName = document.getString("doctor");
                    if (doctorName != null) {
                        doctorCountMap.put(doctorName, doctorCountMap.getOrDefault(doctorName, 0) + 1);
                    }
                }

                if (!doctorCountMap.isEmpty()) {
                    updateChart(doctorCountMap);
                } else {
                    Log.d("ChartActivity", "No data found in appointment collection");
                }

            } else {
                Log.e("ChartActivity", "Error getting documents: ", task.getException());
            }
        });
    }

    private void updateChart(Map<String, Integer> doctorCountMap) {
        ArrayList<BarEntry> barEntryArrayList = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Integer> colorArrayList = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, Integer> entry : doctorCountMap.entrySet()) {
            barEntryArrayList.add(new BarEntry(index, entry.getValue())); // index as x value, count as y value
            labels.add(entry.getKey()); // Doctor names as labels
            colorArrayList.add(getColor(getColorForIndex(index))); // Assign colors dynamically
            index++;
        }

        BarDataSet barDataSet = new BarDataSet(barEntryArrayList, "Doctors");
        barDataSet.setColors(colorArrayList);
        barDataSet.setValueTextSize(14f);

        BarData barData = new BarData(barDataSet);
        barData.setBarWidth(0.9f);

        // Set doctor names on X-axis
        XAxis xAxis = barChart1.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels)); // Assign doctor names
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelRotationAngle(45f); // Rotate labels for better visibility

        barChart1.setPinchZoom(false);
        barChart1.setScaleEnabled(false);
        barChart1.animateY(2000, Easing.EaseInCubic);
        barChart1.getDescription().setEnabled(false);
        barChart1.setFitBars(true);
        barChart1.setData(barData);
        barChart1.invalidate();
    }

    private int getColorForIndex(int index) {
        int[] colorIds = {R.color.bar1, R.color.bar2, R.color.bar3, R.color.bar4, R.color.bar5}; // Add more if needed
        return colorIds[index % colorIds.length]; // Cycle through colors
    }
}
