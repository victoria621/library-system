package by.bntu.library.dto;

public record DashboardStats(long titles, long totalCopies, long availableCopies,
                             long activeLoans, long overdueLoans, long readers) {
}
