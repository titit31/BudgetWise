package com.budgetwise.dto;

import java.util.List;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalStudents;
    private long totalAdmins;
    private List<UserResponse> users;
    private int page;
    private int totalPages;
    private long matchingUsers;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(long totalUsers, long totalStudents, long totalAdmins, List<UserResponse> users, int page, int totalPages, long matchingUsers) {
        this.totalUsers = totalUsers;
        this.totalStudents = totalStudents;
        this.totalAdmins = totalAdmins;
        this.users = users;
        this.page = page;
        this.totalPages = totalPages;
        this.matchingUsers = matchingUsers;
    }

    public int getPage() { return page; }
    public int getTotalPages() { return totalPages; }
    public long getMatchingUsers() { return matchingUsers; }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalAdmins() {
        return totalAdmins;
    }

    public void setTotalAdmins(long totalAdmins) {
        this.totalAdmins = totalAdmins;
    }

    public List<UserResponse> getUsers() {
        return users;
    }

    public void setUsers(List<UserResponse> users) {
        this.users = users;
    }
}
