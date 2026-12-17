package com.example.tms.network;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.example.tms.model.Vehicle;
import com.example.tms.model.VehicleLog;
import com.example.tms.model.VehicleRequest;
import com.example.tms.model.User;

import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {
    private static FirebaseHelper instance;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private FirebaseHelper() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    public FirebaseAuth getAuth() {
        return mAuth;
    }

    public FirebaseFirestore getDb() {
        return db;
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    // Auth Operations
    public void registerUser(String email, String password, OnTaskCompleteListener listener) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && listener != null) {
                    listener.onSuccess("Registration successful");
                } else if (listener != null) {
                    listener.onFailure(task.getException() != null ? task.getException().getMessage() : "Registration failed");
                }
            });
    }

    public void loginUser(String email, String password, OnTaskCompleteListener listener) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && listener != null) {
                    listener.onSuccess("Login successful");
                } else if (listener != null) {
                    listener.onFailure(task.getException() != null ? task.getException().getMessage() : "Authentication failed");
                }
            });
    }

    public void resetPassword(String email, OnTaskCompleteListener listener) {
        mAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && listener != null) {
                    listener.onSuccess("Reset email sent");
                } else if (listener != null) {
                    listener.onFailure(task.getException() != null ? task.getException().getMessage() : "Failed to send reset email");
                }
            });
    }

    // Vehicle Firestore Operations
    public void saveVehicle(Vehicle vehicle, OnTaskCompleteListener listener) {
        db.collection("vehicles")
            .document(String.valueOf(vehicle.getId()))
            .set(vehicle)
            .addOnSuccessListener(aVoid -> {
                if (listener != null) listener.onSuccess("Vehicle saved");
            })
            .addOnFailureListener(e -> {
                if (listener != null) listener.onFailure(e.getMessage());
            });
    }

    // Vehicle Log Operations
    public void saveVehicleLog(VehicleLog log, OnTaskCompleteListener listener) {
        db.collection("vehicle_logs")
            .document(log.getLogId())
            .set(log)
            .addOnSuccessListener(aVoid -> {
                if (listener != null) listener.onSuccess("Vehicle log saved");
            })
            .addOnFailureListener(e -> {
                if (listener != null) listener.onFailure(e.getMessage());
            });
    }

    // Vehicle Request Operations (TO -> CTC -> VC Approval Workflow)
    public void submitVehicleRequest(VehicleRequest request, OnTaskCompleteListener listener) {
        db.collection("vehicle_requests")
            .document(request.getRequestId())
            .set(request)
            .addOnSuccessListener(aVoid -> {
                if (listener != null) listener.onSuccess("Vehicle request submitted");
            })
            .addOnFailureListener(e -> {
                if (listener != null) listener.onFailure(e.getMessage());
            });
    }

    public interface OnTaskCompleteListener {
        void onSuccess(String message);
        void onFailure(String error);
    }
}
