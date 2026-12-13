/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.compprog1282025.dao;

import com.compprog1282025.model.employee.Leave;
import com.compprog1282025.model.employee.Request;
import java.util.List;

/**
 * Compatibility shim — delegates to RequestDAO under the hood.
 * Existing LeaveService and Main.java will compile without changes.
 */
public class LeaveDAO implements DAO<Leave, String> {

    private final RequestDAO requestDAO = new RequestDAO();

    @Override
    public void insert(Leave leave) {
        requestDAO.insert(leaveToRequest(leave));
    }

    @Override
    public void update(Leave leave) {
        requestDAO.update(leaveToRequest(leave));
    }

    @Override
    public void delete(String leaveId) {
        requestDAO.delete(leaveId);
    }

    @Override
    public Leave findById(String leaveId) {
        Request r = requestDAO.findById(leaveId);
        return r != null ? requestToLeave(r) : null;
    }

    @Override
    public List<Leave> getAll() {
        return requestDAO.findPendingByType("LEAVE")
                .stream().map(this::requestToLeave).toList();
    }

    // ── Converters ──────────────────────────────────────────

    private Request leaveToRequest(Leave leave) {
        Request r = new Request();
        r.setRequestId(leave.getLeaveId());
        r.setEmployeeNumber(leave.getEmployeeNumber());
        r.setType("LEAVE");
        r.setCategory("Leave");
        r.setStartDate(leave.getLeaveDate());
        r.setEndDate(leave.getLeaveDate());
        r.setReason(leave.getLeaveReason());
        r.setStatus(leave.getStatus());
        r.setDateFiled(leave.getLeaveDate());
        return r;
    }

    private Leave requestToLeave(Request r) {
        return new Leave(
            r.getRequestId(),
            r.getEmployeeNumber(),
            r.getStartDate(),
            r.getReason(),
            r.getStatus(),
            r.getApprovedByEmployeeNo() != null && !r.getApprovedByEmployeeNo().isBlank()
                ? Integer.parseInt(r.getApprovedByEmployeeNo()) : -1,
            r.getEndDate()
        );
    }
}
