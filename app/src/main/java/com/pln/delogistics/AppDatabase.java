package com.pln.delogistics;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {InfoBarang.class}, version = 3) // Naikkan versi jika terjadi error hash
public abstract class AppDatabase extends RoomDatabase {
    public abstract InfoBarangDao infoBarangDao();
}
