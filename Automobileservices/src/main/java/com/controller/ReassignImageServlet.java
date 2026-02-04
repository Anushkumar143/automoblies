package com.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.db.Dbconnection;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ReassignImageServlet")
public class ReassignImageServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        String imageIdStr = request.getParameter("imageId");
        String username = request.getParameter("username");
        
        if (imageIdStr == null || username == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        
        try {
            int imageId = Integer.parseInt(imageIdStr);
            
            try (Connection con = new Dbconnection().getConnection()) {
                // Check if image is available for reassignment
                String sql = "UPDATE invoice_images SET " +
                           "assigned_to_qc = ?, " +
                           "status = 'qc_in_progress' " +
                           "WHERE image_id = ? " +
                           "AND (assigned_to_qc IS NULL OR assigned_to_qc = ?) " +
                           "AND status IN ('completed', 'skipped')";
                
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, username);
                ps.setInt(2, imageId);
                ps.setString(3, username);
                
                int rows = ps.executeUpdate();
                
                if (rows > 0) {
                    response.setStatus(HttpServletResponse.SC_OK);
                } else {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}