package com.cht.quanlycuahangsach;

import gui.LoginForm;
import javax.swing.SwingUtilities;

public class QuanLyCuaHangSach {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}