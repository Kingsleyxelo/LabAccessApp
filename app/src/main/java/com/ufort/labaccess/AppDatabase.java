package com.ufort.labaccess;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
@Database(entities = {Student.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final ExecutorService databaseWriteExecutor = Executors.newSingleThreadExecutor();

    // Abstract method that provides access to the DAO
    public abstract StudentDao studentDao();
    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "lab_access_database"
                            )
                            .addCallback(seedDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
    private static final RoomDatabase.Callback seedDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            // Populate the database in a background thread
            databaseWriteExecutor.execute(() -> {
                StudentDao dao = INSTANCE.studentDao();

                // Clear existing records
                dao.deleteAll();

                // Insert approved students from assignment sample data
                dao.insertAll(
                        new Student("202232773", "Amahle Dlamini",     true),
                        new Student("202326649", "Sibusiso Nkosi",      true),
                        new Student("202249662", "Thandi Mthembu",      true),
                        new Student("202208089", "Lungelo Zulu",        true),
                        new Student("223037156", "Nompumelelo Khumalo", true),
                        new Student("202395585", "Sipho Ndlovu",        true),
                        new Student("202249511", "Zintle Maqina",       true),
                        new Student("202233667", "Ayanda Mkhize",       true),
                        new Student("202250144", "Bongani Cele",        true),
                        new Student("202228822", "Nokwanda Shabalala",  true)
                );
            });
        }
    };
}
