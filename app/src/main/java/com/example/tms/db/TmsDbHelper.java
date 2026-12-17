package com.example.tms.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tms.model.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class TmsDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "transport_management.db";
    public static final int DB_VERSION = 1;

    public TmsDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "full_name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "is_active INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE vehicles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "registration_number TEXT UNIQUE NOT NULL," +
                "make TEXT NOT NULL," +
                "model TEXT NOT NULL," +
                "vehicle_type TEXT NOT NULL," +
                "fuel_type TEXT NOT NULL," +
                "capacity INTEGER NOT NULL," +
                "engine_number TEXT," +
                "chassis_number TEXT," +
                "purchase_date TEXT," +
                "owner_name TEXT," +
                "status TEXT DEFAULT 'Active'," +
                "remarks TEXT)");

        db.execSQL("CREATE TABLE drivers_staff (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "employee_id TEXT," +
                "staff_type TEXT NOT NULL," +
                "license_number TEXT," +
                "phone_number TEXT," +
                "joining_date TEXT," +
                "designation TEXT," +
                "status TEXT DEFAULT 'Active')");

        db.execSQL("CREATE TABLE driver_schedules (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "driver_id INTEGER NOT NULL," +
                "route_id INTEGER," +
                "schedule_date TEXT NOT NULL," +
                "shift_start TEXT NOT NULL," +
                "shift_end TEXT NOT NULL)");

        db.execSQL("CREATE TABLE overtime_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "driver_id INTEGER NOT NULL," +
                "record_date TEXT NOT NULL," +
                "scheduled_start TEXT NOT NULL," +
                "scheduled_end TEXT NOT NULL," +
                "actual_start TEXT NOT NULL," +
                "actual_end TEXT NOT NULL," +
                "total_hours REAL NOT NULL," +
                "overtime_hours REAL NOT NULL," +
                "status TEXT NOT NULL," +
                "remarks TEXT)");

        db.execSQL("CREATE TABLE areas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "area_name TEXT UNIQUE NOT NULL," +
                "status TEXT DEFAULT 'Active')");

        db.execSQL("CREATE TABLE routes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "route_name TEXT NOT NULL," +
                "start_location TEXT NOT NULL," +
                "end_location TEXT NOT NULL)");

        db.execSQL("CREATE TABLE transport_stops (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "stop_name TEXT NOT NULL," +
                "route_id INTEGER NOT NULL," +
                "area_id INTEGER NOT NULL," +
                "stop_sequence INTEGER NOT NULL," +
                "location TEXT NOT NULL," +
                "status TEXT DEFAULT 'Active')");

        db.execSQL("CREATE TABLE point_times (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "area_id INTEGER NOT NULL," +
                "stop_id INTEGER NOT NULL," +
                "route_id INTEGER NOT NULL," +
                "point_time TEXT NOT NULL," +
                "fare REAL NOT NULL," +
                "status TEXT DEFAULT 'Active')");

        db.execSQL("CREATE TABLE route_assignments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "driver_id INTEGER NOT NULL," +
                "staff_id INTEGER," +
                "route_id INTEGER NOT NULL," +
                "assignment_date TEXT NOT NULL)");

        db.execSQL("CREATE TABLE vehicle_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER," +
                "is_general_purpose INTEGER DEFAULT 0," +
                "log_type TEXT NOT NULL," +
                "vendor_name TEXT," +
                "description TEXT," +
                "log_date TEXT NOT NULL," +
                "is_flagged_inactive INTEGER DEFAULT 0," +
                "cost REAL DEFAULT 0," +
                "extra_summary TEXT)");

        db.execSQL("CREATE TABLE vehicle_sales (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "sale_date TEXT NOT NULL," +
                "sale_price REAL NOT NULL," +
                "buyer_name TEXT NOT NULL," +
                "notes TEXT)");

        db.execSQL("CREATE TABLE vehicle_requests (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "requester_name TEXT NOT NULL," +
                "purpose TEXT NOT NULL," +
                "trip_type TEXT NOT NULL," +
                "travel_scope TEXT NOT NULL," +
                "transport_type TEXT," +
                "from_date TEXT NOT NULL," +
                "to_date TEXT NOT NULL," +
                "pickup_place TEXT NOT NULL," +
                "pickup_datetime TEXT NOT NULL," +
                "passenger_or_load TEXT," +
                "estimated_kms REAL DEFAULT 0," +
                "estimated_time TEXT," +
                "payment_mode TEXT," +
                "phone_number TEXT," +
                "destination TEXT NOT NULL," +
                "approval_stage TEXT DEFAULT 'PENDING_TO'," +
                "last_remarks TEXT)");

        db.execSQL("CREATE TABLE inventory_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "item_name TEXT NOT NULL," +
                "quantity INTEGER NOT NULL DEFAULT 0," +
                "description TEXT," +
                "usage_type TEXT DEFAULT 'Unused'," +
                "status TEXT DEFAULT 'Available'," +
                "inventory_status TEXT DEFAULT 'In Inventory'," +
                "entry_date TEXT," +
                "exit_date TEXT," +
                "location TEXT)");

        db.execSQL("CREATE TABLE budgets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "fiscal_year INTEGER NOT NULL," +
                "fiscal_period TEXT NOT NULL," +
                "budget_code TEXT NOT NULL," +
                "budget_sub_code TEXT," +
                "budget_head TEXT NOT NULL," +
                "allocated_amount REAL NOT NULL," +
                "description TEXT)");

        db.execSQL("CREATE TABLE expenditures (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "budget_id INTEGER NOT NULL," +
                "vehicle_id INTEGER," +
                "bill_number TEXT," +
                "cost REAL NOT NULL," +
                "remarks TEXT," +
                "expense_date TEXT)");

        // Default demo users
        seedDefaultUsers(db);
    }

    private void seedDefaultUsers(SQLiteDatabase db) {
        insertUser(db, "System Admin", "admin@tms.local", "admin123", "ADMIN");
        insertUser(db, "Transport Officer", "to@tms.local", "to123", "TO");
        insertUser(db, "CTC Approver", "ctc@tms.local", "ctc123", "CTC");
        insertUser(db, "Vice Chancellor", "vc@tms.local", "vc123", "VC");
        insertUser(db, "Staff Requester", "staff@tms.local", "staff123", "STAFF");
    }

    private void insertUser(SQLiteDatabase db, String name, String email, String pass, String role) {
        ContentValues cv = new ContentValues();
        cv.put("full_name", name);
        cv.put("email", email);
        cv.put("password", pass);
        cv.put("role", role);
        cv.put("is_active", 1);
        db.insertWithOnConflict("users", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS expenditures");
        db.execSQL("DROP TABLE IF EXISTS budgets");
        db.execSQL("DROP TABLE IF EXISTS inventory_items");
        db.execSQL("DROP TABLE IF EXISTS vehicle_requests");
        db.execSQL("DROP TABLE IF EXISTS vehicle_sales");
        db.execSQL("DROP TABLE IF EXISTS vehicle_logs");
        db.execSQL("DROP TABLE IF EXISTS route_assignments");
        db.execSQL("DROP TABLE IF EXISTS point_times");
        db.execSQL("DROP TABLE IF EXISTS transport_stops");
        db.execSQL("DROP TABLE IF EXISTS routes");
        db.execSQL("DROP TABLE IF EXISTS areas");
        db.execSQL("DROP TABLE IF EXISTS overtime_records");
        db.execSQL("DROP TABLE IF EXISTS driver_schedules");
        db.execSQL("DROP TABLE IF EXISTS drivers_staff");
        db.execSQL("DROP TABLE IF EXISTS vehicles");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    public String authenticateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT role FROM users WHERE LOWER(email)=LOWER(?) AND password=? AND is_active=1",
                new String[]{email.trim(), password}
        );
        String role = null;
        if (c.moveToFirst()) {
            role = c.getString(0);
        }
        c.close();
        return role;
    }

    public long insertVehicle(Vehicle v) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("registration_number", v.getRegistrationNumber());
        cv.put("make", v.getMake());
        cv.put("model", v.getModel());
        cv.put("vehicle_type", v.getVehicleType());
        cv.put("fuel_type", v.getFuelType());
        cv.put("capacity", v.getCapacity());
        cv.put("engine_number", v.getEngineNumber());
        cv.put("chassis_number", v.getChassisNumber());
        cv.put("purchase_date", v.getPurchaseDate());
        cv.put("owner_name", v.getOwnerName());
        cv.put("status", v.getStatus());
        cv.put("remarks", v.getRemarks());
        return db.insert("vehicles", null, cv);
    }

    public int updateVehicle(Vehicle v) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("registration_number", v.getRegistrationNumber());
        cv.put("make", v.getMake());
        cv.put("model", v.getModel());
        cv.put("vehicle_type", v.getVehicleType());
        cv.put("fuel_type", v.getFuelType());
        cv.put("capacity", v.getCapacity());
        cv.put("engine_number", v.getEngineNumber());
        cv.put("chassis_number", v.getChassisNumber());
        cv.put("purchase_date", v.getPurchaseDate());
        cv.put("owner_name", v.getOwnerName());
        cv.put("status", v.getStatus());
        cv.put("remarks", v.getRemarks());
        return db.update("vehicles", cv, "id=?", new String[]{String.valueOf(v.getId())});
    }

    public int deleteVehicle(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("vehicles", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Vehicle> getAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM vehicles ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                Vehicle v = new Vehicle();
                v.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                v.setRegistrationNumber(c.getString(c.getColumnIndexOrThrow("registration_number")));
                v.setMake(c.getString(c.getColumnIndexOrThrow("make")));
                v.setModel(c.getString(c.getColumnIndexOrThrow("model")));
                v.setVehicleType(c.getString(c.getColumnIndexOrThrow("vehicle_type")));
                v.setFuelType(c.getString(c.getColumnIndexOrThrow("fuel_type")));
                v.setCapacity(c.getInt(c.getColumnIndexOrThrow("capacity")));
                v.setEngineNumber(c.getString(c.getColumnIndexOrThrow("engine_number")));
                v.setChassisNumber(c.getString(c.getColumnIndexOrThrow("chassis_number")));
                v.setPurchaseDate(c.getString(c.getColumnIndexOrThrow("purchase_date")));
                v.setOwnerName(c.getString(c.getColumnIndexOrThrow("owner_name")));
                v.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
                v.setRemarks(c.getString(c.getColumnIndexOrThrow("remarks")));
                list.add(v);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }
}