package com.example.laborator4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MasinaDAO {
    @Insert
    void insert(Masina masina);

    @Query("SELECT * FROM Masina")
    List<Masina> selectALL();

    @Query("SELECT * FROM Masina WHERE model = :model")
    List<Masina> selectModel(String model);

    @Update
    void updateMasina(Masina masina);

    @Delete
    void deleteMasina(Masina masina);
}
