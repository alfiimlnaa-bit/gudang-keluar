/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.stbhinneka.gudangkeluar;

import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class koneksi {

    private static Connection koneksi;

    public static Connection getKoneksi() {

        try {

            if (koneksi == null || koneksi.isClosed()) {

                Class.forName("com.mysql.cj.jdbc.Driver");

                String url = "jdbc:mysql://localhost:3306/gudang_keluar";
                String user = "root";
                String password = "";

                koneksi = DriverManager.getConnection(
                        url, user, password);

                System.out.println("Koneksi Berhasil");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(null,
                    "Error Koneksi : " + e.getMessage());

            e.printStackTrace();
            return null;
        }

        return koneksi;
    }
}
