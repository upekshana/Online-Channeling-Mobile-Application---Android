package lk.javainstitute.arogyachannelling;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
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

import java.util.ArrayList;

public class ContactActivity extends AppCompatActivity {

    X x;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        x = new X();
        IntentFilter intentFilter = new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(x,intentFilter);

        Button callButton = findViewById(R.id.callButton);
        callButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_CALL);
                Uri uri = Uri.parse("tel:0712729250");
                intent.setData(uri);
                startActivity(intent);
            }
        });

        Button button7 = findViewById(R.id.button7);
        button7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED){
                    Log.i("Arogya", "SEND_SMS PERMISSION GRANTED");
                }else {
                    Log.i("Arogya", "SEND_SMS PERMISSION DENIED");
                }

                EditText editText1 = findViewById(R.id.editText1);
                String message = editText1.getText().toString();

                String permissionArray[] = new String[1];
                permissionArray[0] = Manifest.permission.SEND_SMS;
                requestPermissions(permissionArray,200);

                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(
                        "0712729250",
                        null,
                        message,
                        null,
                        null);

                editText1.setText("");
                editText1.requestFocus();

            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(x);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 200){
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    Log.i("Arogya", "SEND_SMS PERMISSION GRANTED");
                }else {
                    Log.i("Arogya", "SEND_SMS PERMISSION DENIED");
                }
        }
    }
}

class X extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {

        boolean state = intent.getBooleanExtra("state",false);

        if (state){
            Toast.makeText(context, "Turn off the Airplane Mode", Toast.LENGTH_LONG).show();
        }
    }
}