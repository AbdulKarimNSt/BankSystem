package com.banksystem.config;

import com.banksystem.db.DbConfig;
import com.banksystem.repository.NasabahRepository;
import com.banksystem.repository.LaporanPetugasRepository;
import com.banksystem.repository.RekeningRepository;
import com.banksystem.repository.TransaksiRepository;
import com.banksystem.repository.UserRepository;
import com.banksystem.repository.jdbc.JdbcLaporanPetugasRepository;
import com.banksystem.repository.jdbc.JdbcNasabahRepository;
import com.banksystem.repository.jdbc.JdbcRekeningRepository;
import com.banksystem.repository.jdbc.JdbcTransaksiRepository;
import com.banksystem.repository.jdbc.JdbcUserRepository;
import com.banksystem.service.AuthService;
import com.banksystem.service.LaporanPetugasService;
import com.banksystem.service.LaporanService;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.util.FormatUang;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Menghubungkan service lama ke Spring. Repository dan service dibuat sebagai
 * bean sehingga controller tinggal menyuntiknya lewat constructor.
 */
@Configuration
public class AppConfig {

    /** Memakai satu sumber konfigurasi dengan aplikasi console: config/db.properties. */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(
                System.getProperty("db.driver",
                        "com.mysql.cj.jdbc.Driver")
        );
        dataSource.setUrl(DbConfig.getUrl());
        dataSource.setUsername(DbConfig.getUser());
        dataSource.setPassword(DbConfig.getPassword());
        return dataSource;
    }

    @Bean
    public NasabahRepository nasabahRepository() {
        return new JdbcNasabahRepository();
    }

    @Bean
    public RekeningRepository rekeningRepository() {
        return new JdbcRekeningRepository();
    }

    @Bean
    public TransaksiRepository transaksiRepository() {
        return new JdbcTransaksiRepository();
    }

    @Bean
    public UserRepository userRepository() {
        return new JdbcUserRepository();
    }

    @Bean
    public LaporanPetugasRepository laporanPetugasRepository() {
        return new JdbcLaporanPetugasRepository();
    }

    @Bean
    public AuthService authService(UserRepository userRepository) {
        return new AuthService(userRepository);
    }

    @Bean
    public NasabahService nasabahService(
            NasabahRepository nasabahRepository,
            RekeningRepository rekeningRepository) {

        return new NasabahService(nasabahRepository, rekeningRepository);
    }

    @Bean
    public RekeningService rekeningService(
            NasabahService nasabahService,
            RekeningRepository rekeningRepository) {

        RekeningService service = new RekeningService(
                nasabahService::cariNasabahById, rekeningRepository
        );
        nasabahService.setRekeningService(service);
        return service;
    }

    @Bean
    public TransaksiService transaksiService(
            RekeningRepository rekeningRepository,
            TransaksiRepository transaksiRepository,
            RekeningService rekeningService) {

        return new TransaksiService(
                rekeningRepository,
                transaksiRepository,
                rekeningService::muatUlang,
                rekeningService::cariRekening
        );
    }

    /** Bean agar template Thymeleaf bisa memanggil ${@formatUang.rupiah(...)}. */
    @Bean
    public FormatUang formatUang() {
        return new FormatUang();
    }

    @Bean
    public LaporanService laporanService(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        return new LaporanService(
                nasabahService, rekeningService, transaksiService
        );
    }

    @Bean
    public LaporanPetugasService laporanPetugasService(
            LaporanPetugasRepository laporanPetugasRepository,
            NasabahService nasabahService) {

        return new LaporanPetugasService(
                laporanPetugasRepository, nasabahService
        );
    }
}
