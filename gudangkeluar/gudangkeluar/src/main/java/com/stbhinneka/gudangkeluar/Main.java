package com.stbhinneka.gudangkeluar;

public class Main {
    
    // Semua kode harus berada di dalam method main()
    public static void main(String[] args) {  // ← WAJIB ADA INI
        
        // Set tampilan sistem
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.err.println("LookAndFeel error: " + e.getMessage());
        }

        // Jalankan Form Login
        java.awt.EventQueue.invokeLater(() -> {
            new FormLogin().setVisible(true);
        });

    } // ← penutup method main()

} // ← penutup class main