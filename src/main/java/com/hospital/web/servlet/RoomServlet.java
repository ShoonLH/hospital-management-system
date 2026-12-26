package com.hospital.web.servlet;

import com.hospital.model.Room;
import com.hospital.model.User;
import com.hospital.web.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/rooms")
public class RoomServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        User user = currentUser(request);
        if (user != null && user.getRole() == User.Role.PATIENT) {
            response.sendRedirect(request.getContextPath() + "/patient/portal");
            return;
        } else if (user != null && user.getRole() == User.Role.DOCTOR) {
            response.sendRedirect(request.getContextPath() + "/doctor/portal");
            return;
        }

        Context context = baseContext(request, "Rooms & Beds", "rooms");
        try {
            context.setVariable("rooms", service().getAllRooms());
            context.setVariable("patients", service().getAllPatients());
            context.setVariable("types", Room.Type.values());
            context.setVariable("statuses", Room.Status.values());
        } catch (Exception e) {
            context.setVariable("error", e.getMessage());
            context.setVariable("rooms", java.util.Collections.emptyList());
            context.setVariable("patients", java.util.Collections.emptyList());
            context.setVariable("types", Room.Type.values());
            context.setVariable("statuses", Room.Status.values());
        }
        render(response, "rooms", context);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireLogin(request, response);
        if (response.isCommitted()) return;

        String action = param(request, "action");
        try {
            switch (action) {
                case "create" -> {
                    Room room = new Room();
                    room.setRoomNumber(param(request, "roomNumber"));
                    room.setRoomType(Room.Type.valueOf(param(request, "roomType").toUpperCase()));
                    room.setDailyRate(new BigDecimal(param(request, "dailyRate")));
                    room.setStatus(Room.Status.AVAILABLE);
                    int id = service().addRoom(room);
                    flash(request.getSession(), "Room " + room.getRoomNumber() + " created successfully.");
                }
                case "allocate" -> {
                    int roomId = Integer.parseInt(param(request, "roomId"));
                    int patientId = Integer.parseInt(param(request, "patientId"));
                    if (service().allocateRoom(roomId, patientId)) {
                        flash(request.getSession(), "Room allocated to patient.");
                    } else {
                        flashError(request.getSession(), "Room allocation failed (room may not be available).");
                    }
                }
                case "vacate" -> {
                    int roomId = Integer.parseInt(param(request, "roomId"));
                    if (service().vacateRoom(roomId)) {
                        flash(request.getSession(), "Room vacated successfully.");
                    } else {
                        flashError(request.getSession(), "Failed to vacate room.");
                    }
                }
                case "delete" -> {
                    int roomId = Integer.parseInt(param(request, "roomId"));
                    if (service().deleteRoom(roomId)) {
                        flash(request.getSession(), "Room removed.");
                    } else {
                        flashError(request.getSession(), "Failed to remove room.");
                    }
                }
                default -> flashError(request.getSession(), "Unknown action.");
            }
        } catch (Exception e) {
            flashError(request.getSession(), e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/rooms");
    }
}
