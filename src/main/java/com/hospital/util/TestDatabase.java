/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hospital.util;

import java.sql.Connection;

public class TestDatabase {

    public static void main(String[] args) {

        try {
            Connection conn = DatabaseConnection.getConnection();

            System.out.println("Database Connected Successfully!");

            conn.close();

        } catch (Exception e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}