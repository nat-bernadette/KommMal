package com.example.kommmal;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.HashMap;
import java.util.Map;

public class FirebaseTest extends Activity {

    private TextView status;
    private Button testButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 80, 40, 40);
        layout.setBackgroundColor(Color.WHITE);

        status = new TextView(this);
        status.setText("Firebase noch nicht getestet");
        status.setTextSize(20);
        status.setTextColor(Color.BLACK);

        testButton = new Button(this);
        testButton.setText("Verbindung testen");

        layout.addView(status);
        layout.addView(testButton);

        setContentView(layout);

        testButton.setOnClickListener(
                v -> testeFirebase()
        );
    }

    private void testeFirebase() {

        status.setText("Verbinde mit Firebase...");
        testButton.setEnabled(false);

        FirebaseFirestore db =
                FirebaseFirestore.getInstance();

        DocumentReference dokument =
                db.collection("tests")
                        .document("verbindungstest");

        Map<String, Object> daten = new HashMap<>();
        daten.put("text", "Hallo Firebase!");

        // Nachricht an Firebase senden
        dokument.set(daten)
                .addOnSuccessListener(unused -> {

                    // Nachricht direkt vom Server lesen
                    dokument.get(Source.SERVER)
                            .addOnSuccessListener(snapshot -> {

                                String text =
                                        snapshot.getString("text");

                                if ("Hallo Firebase!".equals(text)) {
                                    status.setText(
                                            "Verbindung erfolgreich!\n"
                                                    + text
                                    );
                                } else {
                                    status.setText(
                                            "Unerwartete Antwort: " + text
                                    );
                                }

                                testButton.setEnabled(true);
                            })
                            .addOnFailureListener(e -> {
                                status.setText(
                                        "Lesefehler: " + e.getMessage()
                                );
                                testButton.setEnabled(true);
                            });

                })
                .addOnFailureListener(e -> {
                    status.setText(
                            "Schreibfehler: " + e.getMessage()
                    );
                    testButton.setEnabled(true);
                });
    }
}
