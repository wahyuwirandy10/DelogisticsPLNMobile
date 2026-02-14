package com.pln.delogistics;

public class ApiConfig {
    public static final String BASE_URL = "http://192.168.137.1/api_delogistics/"; //Sesuaikan dengan doamin hosting
    public static final String LOGIN_URL = BASE_URL + "login_user.php";
    public static final String SAVE_BON_URL = BASE_URL + "save_bon.php";
    public static final String INSERT_BARANG_URL = BASE_URL + "insert_barang.php";
    public static final String GET_ALL_INFO_BARANG_URL = BASE_URL + "get_all_info_barang.php";
    public static final String RECORD_SCAN_URL = BASE_URL + "record_scan.php";
    public static final String AMBIL_SEMUA_BARANG_URL = BASE_URL + "api_qr_inventory/ambil_semua_barang.php";
}
