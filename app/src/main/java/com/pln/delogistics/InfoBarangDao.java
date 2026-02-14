package com.pln.delogistics;
import androidx.room.*;
import java.util.List;

@Dao
public interface InfoBarangDao {
    @Query("SELECT * FROM InfoBarang")
    List<InfoBarang> getAll();

    @Insert
    void insert(InfoBarang barang);

    @Update
    void update(InfoBarang barang);

    @Delete
    void delete(InfoBarang barang);
}
