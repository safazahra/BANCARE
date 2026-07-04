@echo off
title BANCARE - Disaster Management System
echo ==================================================
echo             BANCARE RUNNER SCRIPT
echo ==================================================
echo.

:: 1. Cek JRE/JDK
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java JRE/JDK tidak terdeteksi di PATH system Anda!
    echo Silakan install JDK atau JRE versi 11 ke atas terlebih dahulu.
    echo Anda bisa mendownloadnya dari: https://adoptium.net/
    pause
    exit /b 1
)

:: 2. Cek koneksi MySQL
echo Memeriksa koneksi database MySQL...
netstat -an | find ":3306" >nul
if errorlevel 1 (
    echo [WARNING] MySQL tidak terdeteksi berjalan di port 3306.
    echo Pastikan XAMPP / MySQL Server Anda sudah diaktifkan sebelum menjalankan aplikasi.
    echo.
)

:: 3. Jalankan aplikasi
echo Menjalankan aplikasi BANCARE...
if not exist "dist\BANCARE.jar" (
    echo [ERROR] File 'dist\BANCARE.jar' tidak ditemukan!
    echo Harap lakukan build proyek terlebih dahulu melalui Netbeans atau Ant.
    pause
    exit /b 1
)

cd dist
java -Djava.library.path=lib --module-path lib --add-modules javafx.controls,javafx.fxml,javafx.graphics,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.feather -jar BANCARE.jar
if errorlevel 1 (
    echo.
    echo [ERROR] Gagal menjalankan BANCARE.
    echo Pastikan database 'bancare_db' sudah di-import dan MySQL aktif.
    cd ..
    pause
) else (
    cd ..
)
