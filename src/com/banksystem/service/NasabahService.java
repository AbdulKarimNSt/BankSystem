
package com.banksystem.service;

import com.banksystem.model.Nasabah;
import java.util.ArrayList;
import java.util.List;

public class NasabahService {

    private List<Nasabah> daftarNasabah;

    public NasabahService() {
        daftarNasabah = new ArrayList<>();
    }

    // Menambahkan nasabah
    public boolean tambahNasabah(Nasabah nasabah) {

        if (nasabah == null) {
            return false;
        }

        // Memeriksa NIK agar tidak duplikat
        for (Nasabah data : daftarNasabah) {
            if (data.getNik().equals(nasabah.getNik())) {
                System.out.println("NIK sudah terdaftar!");
                return false;
            }
        }

        daftarNasabah.add(nasabah);
        System.out.println("Nasabah berhasil ditambahkan!");

        return true;
    }

    // Menampilkan semua nasabah
    public void tampilkanSemuaNasabah() {

        if (daftarNasabah.isEmpty()) {
            System.out.println("Belum ada data nasabah.");
            return;
        }

        for (Nasabah nasabah : daftarNasabah) {
            nasabah.tampilkanData();
            System.out.println("-------------------------");
        }
    }

    // Mencari nasabah berdasarkan NIK
    public Nasabah cariNasabah(String nik) {

        for (Nasabah nasabah : daftarNasabah) {
            if (nasabah.getNik().equals(nik)) {
                return nasabah;
            }
        }

        return null;
    }

    // Mengubah data nasabah
    public boolean ubahNasabah(
        String nik,
        String nama,
        String alamat,
        String telepon,
        String email
    ) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            return false;
        }

        nasabah.setNama(nama);
        nasabah.setAlamat(alamat);
        nasabah.setNoTelepon(telepon);
        nasabah.setEmail(email);

        return true;
    }

    // Menghapus nasabah
    public boolean hapusNasabah(String nik) {

        Nasabah nasabah = cariNasabah(nik);

        if (nasabah == null) {
            return false;
        }

        daftarNasabah.remove(nasabah);
        return true;
    }

    // Menghitung jumlah nasabah
    public int getJumlahNasabah() {
        return daftarNasabah.size();
    }

}
