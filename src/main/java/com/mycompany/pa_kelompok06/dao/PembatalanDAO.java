package com.mycompany.pa_kelompok06.dao;

import com.mycompany.pa_kelompok06.model.Pembatalan;
import com.mycompany.pa_kelompok06.model.Refund;
import java.sql.SQLException;

public interface PembatalanDAO {
    void simpanPembatalan(Pembatalan pb, Refund refund) throws SQLException;
}
